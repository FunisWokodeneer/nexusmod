package com.nexus.server.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.nexus.server.tracks.TrackLinker;
import com.nexus.server.tracks.TrackNetwork;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

/**
 * /track (admin only): list, show and remove track connections.
 * Connecting tracks is done in the world: hold a Nexus Track, sneak + right-click track ends.
 */
public class TrackNetworkCommands {

	private static boolean isAdmin(CommandSourceStack source) {
		return source.permissions().hasPermission(Permissions.COMMANDS_ADMIN);
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("track")
				.requires(TrackNetworkCommands::isAdmin)
				.executes(ctx -> help(ctx.getSource()))
				.then(Commands.literal("list").executes(ctx -> list(ctx.getSource())))
				.then(Commands.literal("show").executes(ctx -> show(ctx.getSource())))
				.then(Commands.literal("remove")
					.then(Commands.argument("id", IntegerArgumentType.integer(1))
						.executes(ctx -> remove(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "id"))))));
		});
	}

	private static int help(CommandSourceStack src) {
		src.sendSuccess(() -> Component.literal("§b=== Tracks ==="), false);
		src.sendSuccess(() -> Component.literal("§fConnect: §7hold a Nexus Track, SNEAK + right-click one end of a placed track, then an end of another."), false);
		src.sendSuccess(() -> Component.literal("§f/track list §7- all connections"), false);
		src.sendSuccess(() -> Component.literal("§f/track show §7- sparkle the paths near you for 10 seconds"), false);
		src.sendSuccess(() -> Component.literal("§f/track remove <id> §7- delete a connection"), false);
		return 1;
	}

	private static int list(CommandSourceStack src) {
		var all = TrackNetwork.get().all();
		if (all.isEmpty()) {
			src.sendSuccess(() -> Component.literal("§7No track connections yet."), false);
			return 1;
		}
		for (TrackNetwork.Connection c : all) {
			src.sendSuccess(() -> Component.literal(String.format(
				"§f#%d §7%s §8->§7 %s §8| §e%.1f blocks",
				c.id, c.a.describe(), c.b.describe(), c.curve.length)), false);
		}
		return 1;
	}

	private static int show(CommandSourceStack src) {
		if (src.getPlayer() == null) {
			src.sendFailure(Component.literal("Only players can use this"));
			return 0;
		}
		TrackLinker.showFor(src.getPlayer().getUUID());
		src.sendSuccess(() -> Component.literal("§aShowing track paths near you for 10 seconds."), false);
		return 1;
	}

	private static int remove(CommandSourceStack src, int id) {
		if (TrackNetwork.get().remove(id)) {
			src.sendSuccess(() -> Component.literal("§aRemoved track #" + id + "."), true);
			return 1;
		}
		src.sendFailure(Component.literal("No track connection with id " + id));
		return 0;
	}
}
