package com.nexus.server.government;

import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nexus.server.commands.CommandSuggest;
import com.nexus.server.phone.PhoneData;
import com.nexus.server.phone.PhoneService;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.List;
import java.util.UUID;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** The /gov command. */
public class GovernmentCommands {
	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(literal("gov")
			.executes(c -> info(c.getSource()))
			.then(literal("info").executes(c -> info(c.getSource())))
			.then(literal("leader").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
				.then(literal("none").executes(c -> leader(c.getSource(), null)))
				.then(player().executes(c -> leader(c.getSource(), name(c)))))
			.then(literal("official")
				.then(literal("add").then(player().executes(c -> official(c.getSource(), name(c), true))))
				.then(literal("remove").then(player().executes(c -> official(c.getSource(), name(c), false)))))
			.then(literal("limit").then(argument("amount", IntegerArgument.integer(0, 1000000))
				.executes(c -> limit(c.getSource(), IntegerArgument.getInteger(c, "amount")))))
			.then(literal("donate").then(argument("amount", IntegerArgument.integer(1, 1000000))
				.executes(c -> donate(c.getSource(), IntegerArgument.getInteger(c, "amount")))))
			.then(literal("pay").then(player().then(argument("amount", IntegerArgument.integer(1, 1000000))
				.then(argument("reason", StringArgument.greedyString()).executes(c -> pay(c.getSource(), name(c),
					IntegerArgument.getInteger(c, "amount"), StringArgument.getString(c, "reason")))))))
			.then(literal("jobs").executes(c -> jobs(c.getSource())))
			.then(literal("job")
				.then(literal("post").then(argument("amount", IntegerArgument.integer(1, 1000000))
					.then(argument("description", StringArgument.greedyString()).executes(c -> post(c.getSource(),
						IntegerArgument.getInteger(c, "amount"), StringArgument.getString(c, "description"))))))
				.then(literal("take").then(id().executes(c -> job(c.getSource(), "take", jobId(c)))))
				.then(literal("done").then(id().executes(c -> job(c.getSource(), "done", jobId(c)))))
				.then(literal("approve").then(id().executes(c -> job(c.getSource(), "approve", jobId(c)))))
				.then(literal("cancel").then(id().executes(c -> job(c.getSource(), "cancel", jobId(c))))))
			.then(literal("log").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).executes(c -> log(c.getSource())))));
	}

	private static RequiredArgumentBuilder<CommandSourceStack, String> player() {
		return argument("player", StringArgument.word())
			.suggests(CommandSuggest.of(() -> PhoneData.get().knownNames()));
	}

	private static RequiredArgumentBuilder<CommandSourceStack, Integer> id() {
		return argument("id", IntegerArgument.integer(1));
	}

	private static String name(CommandContext<CommandSourceStack> c) {
		return StringArgument.getString(c, "player");
	}

	private static int jobId(CommandContext<CommandSourceStack> c) {
		return IntegerArgument.getInteger(c, "id");
	}

	private static boolean admin(CommandSourceStack s) {
		return s.permissions().hasPermission(Permissions.COMMANDS_ADMIN);
	}

	private static int say(CommandSourceStack s, String text) {
		s.sendSystemMessage(Component.literal(text));
		return 1;
	}

	private static String nameOf(String id) {
		return id == null ? "nobody" : PhoneData.get().nameOf(UUID.fromString(id));
	}

	private static void notify(CommandSourceStack s, String id, String text) {
		ServerPlayer p = PhoneService.online(s.getServer(), UUID.fromString(id));
		if (p != null) {
			PhoneService.tell(p, text);
		}
	}

	private static int info(CommandSourceStack s) {
		Government.State g = Government.state();
		StringBuilder officials = new StringBuilder();
		for (String id : g.officials) {
			officials.append(officials.length() == 0 ? "" : ", ").append(nameOf(id));
		}
		say(s, "\u00a7b=== Government ===");
		say(s, "Leader: " + nameOf(g.leader));
		say(s, "Officials: " + (officials.length() == 0 ? "none" : officials));
		return say(s, "Treasury: $" + g.treasury + " (official daily limit $" + g.dailyLimit + ")");
	}

	private static int leader(CommandSourceStack s, String name) {
		UUID id = name == null ? null : PhoneData.get().findByName(name);
		if (name != null && id == null) {
			return say(s, "\u00a7cNo player called " + name + " has joined.");
		}
		Government.state().leader = id == null ? null : id.toString();
		Government.log("Leader set to " + (name == null ? "nobody" : name));
		Government.save();
		return say(s, "\u00a7aLeader is now " + (name == null ? "nobody" : name) + ".");
	}

	private static boolean leaderOrAdmin(CommandSourceStack s) {
		ServerPlayer p = s.getPlayer();
		return admin(s) || (p != null && Government.isLeader(p.getUUID()));
	}

	private static int official(CommandSourceStack s, String name, boolean add) {
		if (!leaderOrAdmin(s)) {
			return say(s, "\u00a7cOnly the leader or an admin can do that.");
		}
		UUID id = PhoneData.get().findByName(name);
		if (id == null) {
			return say(s, "\u00a7cNo player called " + name + " has joined.");
		}
		if (add) {
			Government.state().officials.add(id.toString());
		} else {
			Government.state().officials.remove(id.toString());
		}
		Government.log(name + (add ? " appointed official" : " removed as official"));
		Government.save();
		return say(s, "\u00a7a" + name + (add ? " is now an official." : " is no longer an official."));
	}

	private static int limit(CommandSourceStack s, int amount) {
		if (!leaderOrAdmin(s)) {
			return say(s, "\u00a7cOnly the leader or an admin can do that.");
		}
		Government.state().dailyLimit = amount;
		Government.log("Daily limit set to $" + amount);
		Government.save();
		return say(s, "\u00a7aOfficials can now spend $" + amount + " a day each.");
	}

	private static int donate(CommandSourceStack s, int amount) throws CommandSyntaxException {
		ServerPlayer p = s.getPlayerOrException();
		if (!Government.donate(p.getUUID(), p.getName().getString(), amount)) {
			return say(s, "\u00a7cYou can't donate that much right now.");
		}
		return say(s, "\u00a7aYou donated $" + amount + " to the treasury.");
	}

	private static int pay(CommandSourceStack s, String name, int amount, String reason) throws CommandSyntaxException {
		ServerPlayer p = s.getPlayerOrException();
		UUID to = PhoneData.get().findByName(name);
		if (to == null) {
			return say(s, "\u00a7cNo player called " + name + " has joined.");
		}
		String error = Government.spend(p.getUUID(), p.getName().getString(), to, name, amount, reason);
		if (error != null) {
			return say(s, "\u00a7c" + error);
		}
		notify(s, to.toString(), "\u00a7aThe government paid you $" + amount + ": " + reason);
		return say(s, "\u00a7aPaid " + name + " $" + amount + ".");
	}

	private static int jobs(CommandSourceStack s) {
		List<Government.Job> list = Government.state().jobs;
		if (list.isEmpty()) {
			return say(s, "No government jobs right now.");
		}
		for (Government.Job j : list) {
			String status = j.worker == null ? "open" : (j.done ? "waiting for approval: " : "taken by ") + nameOf(j.worker);
			say(s, "#" + j.id + " $" + j.pay + " " + j.description + " \u00a77(" + status + ")");
		}
		return say(s, "\u00a77Use /gov job take <id>, then /gov job done <id>.");
	}

	private static int post(CommandSourceStack s, int amount, String description) throws CommandSyntaxException {
		ServerPlayer p = s.getPlayerOrException();
		if (!Government.isOfficial(p.getUUID())) {
			return say(s, "\u00a7cOnly the leader and officials can post jobs.");
		}
		Government.State g = Government.state();
		if (g.jobs.size() >= 50) {
			return say(s, "\u00a7cThere are already 50 jobs. Cancel some first.");
		}
		Government.Job j = new Government.Job();
		j.id = g.nextJobId++;
		j.pay = amount;
		j.description = description;
		j.postedBy = p.getUUID().toString();
		g.jobs.add(j);
		Government.log(p.getName().getString() + " posted job #" + j.id + " ($" + amount + "): " + description);
		Government.save();
		return say(s, "\u00a7aPosted job #" + j.id + ".");
	}

	private static int job(CommandSourceStack s, String action, int id) throws CommandSyntaxException {
		ServerPlayer p = s.getPlayerOrException();
		String me = p.getUUID().toString();
		Government.State g = Government.state();
		Government.Job j = g.jobs.stream().filter(x -> x.id == id).findFirst().orElse(null);
		if (j == null) {
			return say(s, "\u00a7cThere is no job #" + id + ".");
		}
		switch (action) {
			case "take" -> {
				if (j.worker != null) {
					return say(s, "\u00a7cThat job is already taken.");
				}
				j.worker = me;
			}
			case "done" -> {
				if (!me.equals(j.worker)) {
					return say(s, "\u00a7cYou haven't taken that job.");
				}
				j.done = true;
				notify(s, j.postedBy, "\u00a7eJob #" + id + " is finished. Check it, then /gov job approve " + id);
			}
			case "approve" -> {
				if (!j.done || j.worker == null) {
					return say(s, "\u00a7cThat job isn't marked done yet.");
				}
				String error = Government.spend(p.getUUID(), p.getName().getString(), UUID.fromString(j.worker),
					nameOf(j.worker), j.pay, "job #" + id + " " + j.description);
				if (error != null) {
					return say(s, "\u00a7c" + error);
				}
				notify(s, j.worker, "\u00a7aJob #" + id + " approved. You were paid $" + j.pay + ".");
				g.jobs.remove(j);
			}
			default -> {
				if (!Government.isOfficial(p.getUUID())) {
					return say(s, "\u00a7cOnly the leader and officials can cancel jobs.");
				}
				g.jobs.remove(j);
				Government.log(p.getName().getString() + " cancelled job #" + id);
			}
		}
		Government.save();
		return say(s, "\u00a7aDone: " + action + " job #" + id + ".");
	}

	private static int log(CommandSourceStack s) {
		List<String> log = Government.state().log;
		if (log.isEmpty()) {
			return say(s, "The government log is empty.");
		}
		for (String line : log.subList(Math.max(0, log.size() - 20), log.size())) {
			say(s, line);
		}
		return 1;
	}
}
