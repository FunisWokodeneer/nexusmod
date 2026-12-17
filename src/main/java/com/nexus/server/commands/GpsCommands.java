package com.nexus.server.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.nexus.server.phone.GpsService;
import com.nexus.server.phone.PhoneData;
import com.nexus.server.phone.PhoneUI;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** /gps and /messages <player> */
public class GpsCommands {

	private static int run(CommandContext<CommandSourceStack> ctx, Consumer<ServerPlayer> action) {
		ServerPlayer p = ctx.getSource().getPlayer();
		if (p == null) return 0;
		action.accept(p);
		return 1;
	}

	/** /gps <word> <name> */
	private static LiteralArgumentBuilder<CommandSourceStack> named(String word, BiConsumer<ServerPlayer, String> action) {
		return Commands.literal(word)
			.then(Commands.argument("name", StringArgumentType.word())
				.suggests((ctx, builder) -> {
					ServerPlayer p = ctx.getSource().getPlayer();
					if (p != null && (word.equals("place") || word.equals("forget"))) {
						return SharedSuggestionProvider.suggest(PhoneData.get().places(p.getUUID()).keySet(), builder);
					}
					return SharedSuggestionProvider.suggest(PhoneData.get().knownNames(), builder);
				})
				.executes(ctx -> run(ctx, p -> action.accept(p, StringArgumentType.getString(ctx, "name")))));
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("gps")
				.executes(ctx -> run(ctx, p -> PhoneUI.openApp(p, "gps")))
				.then(named("to", GpsService::toPlayer))
				.then(named("pin", GpsService::toPlayer))
				.then(named("place", GpsService::toPlace))
				.then(named("save", GpsService::save))
				.then(named("forget", GpsService::forget))
				.then(named("live", GpsService::shareLive))
				.then(Commands.literal("unshare").executes(ctx -> run(ctx, GpsService::unshare)))
				.then(Commands.literal("stop").executes(ctx -> run(ctx, GpsService::stop)))
				.then(Commands.literal("coords")
					.then(Commands.argument("x", IntegerArgumentType.integer())
						.then(Commands.argument("z", IntegerArgumentType.integer())
							.executes(ctx -> run(ctx, p -> GpsService.toCoords(p,
								IntegerArgumentType.getInteger(ctx, "x"), IntegerArgumentType.getInteger(ctx, "z"))))))));

			// Adds "/messages <player>" to the existing /messages command
			dispatcher.register(Commands.literal("messages")
				.then(Commands.argument("player", StringArgumentType.word())
					.executes(ctx -> run(ctx, p -> PhoneUI.openThread(p, StringArgumentType.getString(ctx, "player"))))));
		});
	}
}
