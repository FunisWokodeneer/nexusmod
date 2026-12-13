package com.nexus.server.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.nexus.server.phone.JavaPhoneUI;
import com.nexus.server.phone.PhoneData;
import com.nexus.server.phone.PhoneItem;
import com.nexus.server.phone.PhoneService;
import com.nexus.server.phone.PhoneUI;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.UUID;

/**
 * Phone commands: /phone, /text, /reply, /messages, /call, /answer, /hangup, /c, /911
 */
public class PhoneCommands {

	private static final SuggestionProvider<CommandSourceStack> PLAYERS =
		(ctx, builder) -> SharedSuggestionProvider.suggest(PhoneData.get().knownNames(), builder);

	@FunctionalInterface
	private interface PlayerAction {
		void run(ServerPlayer player);
	}

	private static int run(CommandContext<CommandSourceStack> ctx, PlayerAction action) {
		ServerPlayer p = ctx.getSource().getPlayer();
		if (p == null) {
			ctx.getSource().sendFailure(Component.literal("Only players can use this command"));
			return 0;
		}
		action.run(p);
		return 1;
	}

	private static boolean isAdmin(CommandSourceStack src) {
		return src.permissions().hasPermission(Permissions.COMMANDS_ADMIN);
	}

	private static String arg(CommandContext<CommandSourceStack> ctx, String name) {
		return StringArgumentType.getString(ctx, name);
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

			// /phone, /phone get, /phone app <id>, /phone share <player>, /phone collect
			dispatcher.register(Commands.literal("phone")
				.executes(ctx -> run(ctx, PhoneUI::open))
				.then(Commands.literal("get")
					.executes(ctx -> run(ctx, PhoneItem::give)))
				.then(Commands.literal("app")
					.then(Commands.argument("id", StringArgumentType.word())
						.executes(ctx -> run(ctx, p -> PhoneUI.openApp(p, arg(ctx, "id"))))))
				.then(Commands.literal("share")
					.then(Commands.argument("player", StringArgumentType.word()).suggests(PLAYERS)
						.executes(ctx -> run(ctx, p -> PhoneService.shareLocation(p, arg(ctx, "player"))))))
				.then(Commands.literal("collect")
					.executes(ctx -> run(ctx, PhoneService::collectBusiness))));

			// Texting
			dispatcher.register(Commands.literal("text")
				.then(Commands.argument("player", StringArgumentType.word()).suggests(PLAYERS)
					.then(Commands.argument("message", StringArgumentType.greedyString())
						.executes(ctx -> run(ctx, p -> PhoneService.sendText(p, arg(ctx, "player"), arg(ctx, "message")))))));

			dispatcher.register(Commands.literal("reply")
				.then(Commands.argument("message", StringArgumentType.greedyString())
					.executes(ctx -> run(ctx, p -> PhoneService.reply(p, arg(ctx, "message"))))));

			dispatcher.register(Commands.literal("messages")
				.executes(ctx -> run(ctx, p -> PhoneUI.openApp(p, "messages"))));

			// Calling
			dispatcher.register(Commands.literal("call")
				.then(Commands.argument("player", StringArgumentType.word()).suggests(PLAYERS)
					.executes(ctx -> run(ctx, p -> PhoneService.call(p, arg(ctx, "player"))))));

			dispatcher.register(Commands.literal("answer")
				.executes(ctx -> run(ctx, PhoneService::answer)));

			dispatcher.register(Commands.literal("hangup")
				.executes(ctx -> run(ctx, PhoneService::hangup)));

			dispatcher.register(Commands.literal("c")
				.then(Commands.argument("message", StringArgumentType.greedyString())
					.executes(ctx -> run(ctx, p -> PhoneService.say(p, arg(ctx, "message"))))));

			// 911
			dispatcher.register(Commands.literal("911")
				.executes(ctx -> run(ctx, p -> PhoneService.call911(p, "EMERGENCY", "")))
				.then(Commands.literal("call")
					.then(Commands.argument("type", StringArgumentType.word())
						.executes(ctx -> run(ctx, p -> PhoneService.call911(p, arg(ctx, "type"), "")))
						.then(Commands.argument("description", StringArgumentType.greedyString())
							.executes(ctx -> run(ctx, p -> PhoneService.call911(p, arg(ctx, "type"), arg(ctx, "description")))))))
				.then(Commands.literal("pending")
					.executes(ctx -> run(ctx, p -> {
						if (PhoneService.canRespond911(p)) {
							JavaPhoneUI.showPending911(p);
						} else {
							PhoneService.tell(p, "§cOnly 911 officers and admins can see open calls.");
						}
					})))
				.then(Commands.literal("accept")
					.then(Commands.argument("id", StringArgumentType.word())
						.executes(ctx -> run(ctx, p -> PhoneService.accept911(p, arg(ctx, "id"))))))
				.then(Commands.literal("resolve")
					.then(Commands.argument("id", StringArgumentType.word())
						.executes(ctx -> run(ctx, p -> PhoneService.resolve911(p, arg(ctx, "id"))))))
				.then(Commands.literal("officer")
					.requires(PhoneCommands::isAdmin)
					.then(Commands.literal("add")
						.then(Commands.argument("player", StringArgumentType.word()).suggests(PLAYERS)
							.executes(ctx -> setOfficer(ctx, true))))
					.then(Commands.literal("remove")
						.then(Commands.argument("player", StringArgumentType.word()).suggests(PLAYERS)
							.executes(ctx -> setOfficer(ctx, false))))));
		});
	}

	/** Admin only: make someone a 911 officer (or remove them). Works from the console too. */
	private static int setOfficer(CommandContext<CommandSourceStack> ctx, boolean officer) {
		String name = arg(ctx, "player");
		UUID id = PhoneData.get().findByName(name);
		if (id == null) {
			ctx.getSource().sendFailure(Component.literal("No player named " + name + " has joined this server."));
			return 0;
		}
		PhoneData.get().setOfficer(id, officer);
		String realName = PhoneData.get().nameOf(id);
		ctx.getSource().sendSuccess(() -> Component.literal(realName + (officer ? " is now a 911 officer." : " is no longer a 911 officer.")), true);

		ServerPlayer target = PhoneService.online(ctx.getSource().getServer(), id);
		if (target != null) {
			PhoneService.tell(target, officer ? "§aYou are now a 911 officer. Use /911 pending." : "§eYou are no longer a 911 officer.");
		}
		return 1;
	}
}
