package com.nexus.server.commands;

import com.nexus.server.economy.EarningService;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** /earnings: how much you've earned today from mining, farming and fighting. */
public class EarningCommands {

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(Commands.literal("earnings").executes(ctx -> {
				ServerPlayer p = ctx.getSource().getPlayer();
				if (p == null) {
					ctx.getSource().sendFailure(Component.literal("Only players can use this command"));
					return 0;
				}
				double earned = EarningService.earnedToday(p.getUUID());
				p.sendSystemMessage(Component.literal(String.format(
					"§bToday you've earned §e$%.2f§b of §e$%.0f§b from mining, farming and monsters. "
						+ "§7Resets at midnight Pacific time.", earned, EarningService.DAILY_CAP)));
				return 1;
			})));
	}
}
