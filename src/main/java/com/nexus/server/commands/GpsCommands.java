package com.nexus.server.commands;

import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.nexus.server.phone.GpsService;
import com.nexus.server.phone.PhoneData;
import com.nexus.server.phone.PhoneUI;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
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
			.then(Commands.argument("name", StringArgument.word())
				.suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> {
					// Saved places for "place" and "forget", player names for everything else
					if (ctx.getSource().entity() instanceof ServerPlayer p && (word.equals("place") || word.equals("forget"))) {
						return SuggestionContext.suggest(PhoneData.get().places(p.getUUID()).keySet(), builder);
					}
					return SuggestionContext.suggest(PhoneData.get().knownNames(), builder);
				}))
				.executes(ctx -> run(ctx, p -> action.accept(p, StringArgument.getString(ctx, "name")))));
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
					.then(Commands.argument("x", IntegerArgument.integer())
						.then(Commands.argument("z", IntegerArgument.integer())
							.executes(ctx -> run(ctx, p -> GpsService.toCoords(p,
								IntegerArgument.getInteger(ctx, "x"), IntegerArgument.getInteger(ctx, "z"))))))));

			// Adds "/messages <player>" to the existing /messages command
			dispatcher.register(Commands.literal("messages")
				.then(Commands.argument("player", StringArgument.word())
					.executes(ctx -> run(ctx, p -> PhoneUI.openThread(p, StringArgument.getString(ctx, "player"))))));
		});
	}
}
