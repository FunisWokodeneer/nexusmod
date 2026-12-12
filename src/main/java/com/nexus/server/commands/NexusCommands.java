package com.nexus.server.commands;

import com.nexus.server.NexusServer;
import com.nexus.server.progression.ProgressionManager;
import com.nexus.server.features.PlaystyleSystem;
import com.nexus.server.features.CommunityGoals;
import com.nexus.server.geyser.GeyserIntegration;
import com.nexus.server.whitelist.WhitelistManager;
import com.nexus.server.economy.EconomySystem;
import com.nexus.server.util.NexusUtils;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

/**
 * Registers custom Nexus Server commands.
 * Handles player progression queries, stats, events, and server management.
 */
public class NexusCommands {

	public static void registerCommands() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(
				Commands.literal("nexus")
					.then(Commands.literal("stats")
						.executes(ctx -> executeStats(ctx.getSource()))
					)
					.then(Commands.literal("progress")
						.executes(ctx -> executeProgress(ctx.getSource()))
					)
					.then(Commands.literal("playstyle")
						.executes(ctx -> executePlaystyle(ctx.getSource()))
					)
					.then(Commands.literal("events")
						.executes(ctx -> executeEvents(ctx.getSource()))
					)
					.then(Commands.literal("goals")
						.executes(ctx -> executeGoals(ctx.getSource()))
					)
					.then(Commands.literal("crossplatform")
						.executes(ctx -> executeCrossPlatform(ctx.getSource()))
					)
					.then(Commands.literal("whitelist")
						.then(Commands.literal("add")
							.then(Commands.argument("player", net.minecraft.commands.arguments.StringArgument.string())
								.executes(ctx -> executeWhitelistAdd(ctx.getSource(), net.minecraft.commands.arguments.StringArgument.getString(ctx, "player")))
							)
						)
						.then(Commands.literal("remove")
							.then(Commands.argument("player", net.minecraft.commands.arguments.StringArgument.string())
								.executes(ctx -> executeWhitelistRemove(ctx.getSource(), net.minecraft.commands.arguments.StringArgument.getString(ctx, "player")))
							)
						)
						.then(Commands.literal("list")
							.executes(ctx -> executeWhitelistList(ctx.getSource()))
						)
						.then(Commands.literal("enable")
							.executes(ctx -> executeWhitelistEnable(ctx.getSource()))
						)
						.then(Commands.literal("disable")
							.executes(ctx -> executeWhitelistDisable(ctx.getSource()))
						)
						.then(Commands.literal("status")
							.executes(ctx -> executeWhitelistStatus(ctx.getSource()))
						)
					)
					.then(Commands.literal("info")
						.executes(ctx -> executeInfo(ctx.getSource()))
					)
					.then(Commands.literal("train")
						.executes(ctx -> executeTrainHelp(ctx.getSource()))
						.then(Commands.literal("spawn")
							.then(Commands.argument("type", net.minecraft.commands.arguments.StringArgument.string())
								.executes(ctx -> handleTrainCommand(ctx.getSource(), new String[]{"spawn", net.minecraft.commands.arguments.StringArgument.getString(ctx, "type")}))
							)
						)
						.then(Commands.literal("list")
							.executes(ctx -> handleTrainCommand(ctx.getSource(), new String[]{"list"}))
						)
						.then(Commands.literal("info")
							.then(Commands.argument("uuid", net.minecraft.commands.arguments.StringArgument.string())
								.executes(ctx -> handleTrainCommand(ctx.getSource(), new String[]{"info", net.minecraft.commands.arguments.StringArgument.getString(ctx, "uuid")}))
							)
						)
						.then(Commands.literal("ride")
							.then(Commands.argument("uuid", net.minecraft.commands.arguments.StringArgument.string())
								.executes(ctx -> handleTrainCommand(ctx.getSource(), new String[]{"ride", net.minecraft.commands.arguments.StringArgument.getString(ctx, "uuid")}))
							)
						)
					)
			);
		});
		
		// Register economy command separately
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(
				Commands.literal("economy")
					.executes(ctx -> executeEconomyHelp(ctx.getSource()))
					.then(Commands.literal("balance")
						.executes(ctx -> handleEconomyCommand(ctx.getSource(), new String[]{"balance"}))
					)
					.then(Commands.literal("activities")
						.executes(ctx -> handleEconomyCommand(ctx.getSource(), new String[]{"activities"}))
						.then(Commands.argument("category", net.minecraft.commands.arguments.StringArgument.string())
							.executes(ctx -> handleEconomyCommand(ctx.getSource(), new String[]{"activities", net.minecraft.commands.arguments.StringArgument.getString(ctx, "category")}))
						)
					)
					.then(Commands.literal("profile")
						.executes(ctx -> handleEconomyCommand(ctx.getSource(), new String[]{"profile"}))
					)
					.then(Commands.literal("market")
						.executes(ctx -> handleEconomyCommand(ctx.getSource(), new String[]{"market"}))
					)
					.then(Commands.literal("pay")
						.then(Commands.argument("player", net.minecraft.commands.arguments.StringArgument.string())
							.then(Commands.argument("amount", net.minecraft.commands.arguments.DoubleArgument.doubleArg())
								.executes(ctx -> handleEconomyCommand(ctx.getSource(), new String[]{"pay", net.minecraft.commands.arguments.StringArgument.getString(ctx, "player"), String.valueOf(net.minecraft.commands.arguments.DoubleArgument.getDouble(ctx, "amount"))}))
							)
						)
					)
					.then(Commands.literal("top")
						.executes(ctx -> handleEconomyCommand(ctx.getSource(), new String[]{"top"}))
					)
			);
		});

		NexusServer.LOGGER.info("🎮 Nexus commands registered");
	}

	private static int executeStats(CommandSourceStack source) {
		ProgressionManager manager = ProgressionManager.getInstance();
		int totalPlayers = manager.getTotalPlayersProgressed();
		source.sendSuccess(() -> NexusUtils.createServerMessage(
			"Server Stats: " + totalPlayers + " players are having fun! 🎉"
		), false);
		return 1;
	}

	private static int executeProgress(CommandSourceStack source) {
		if (source.getPlayer() == null) {
			source.sendFailure(Component.literal("This command can only be run by a player"));
			return 0;
		}

		java.util.UUID playerId = source.getPlayer().getUUID();
		ProgressionManager manager = ProgressionManager.getInstance();
		var progress = manager.getOrCreatePlayer(playerId);

		source.sendSuccess(() -> NexusUtils.createServerMessage(
			String.format("Your Progress - Level: %d ⭐ | XP: %d",
				progress.getExperienceLevel(),
				progress.getTotalExperience())
		), false);

		return 1;
	}

	private static int executePlaystyle(CommandSourceStack source) {
		if (source.getPlayer() == null) {
			source.sendFailure(Component.literal("This command can only be run by a player"));
			return 0;
		}

		java.util.UUID playerId = source.getPlayer().getUUID();
		PlaystyleSystem.Playstyle style = PlaystyleSystem.getPlayerPlaystyle(playerId);

		if (style == null) {
			source.sendSuccess(() -> NexusUtils.createInfoMessage(
				"You haven't chosen a playstyle yet! Options: explorer, builder, fighter, collector"
			), false);
		} else {
			int level = PlaystyleSystem.getPlaystyleLevel(playerId);
			source.sendSuccess(() -> NexusUtils.createServerMessage(
				String.format("Your Playstyle: %s (Level %d) | %s",
					style.getDisplayName(), level, PlaystyleSystem.getPlaystyleBonuses(style))
			), false);
		}

		return 1;
	}

	private static int executeEvents(CommandSourceStack source) {
		source.sendSuccess(() -> NexusUtils.createEventAnnouncement(
			"Upcoming Events", "Check back soon for exciting server-wide events!"
		), false);
		return 1;
	}

	private static int executeGoals(CommandSourceStack source) {
		var goals = CommunityGoals.getActiveGoals();
		source.sendSuccess(() -> NexusUtils.createServerMessage(
			"🎯 Active Community Goals:"
		), false);

		for (CommunityGoals.Goal goal : goals) {
			source.sendSuccess(() -> Component.literal(
				String.format("%s %s - %s%% Complete %s",
					goal.emoji, goal.name, 
					(int) goal.getCompletionPercentage(),
					goal.getProgressBar())
			), false);
		}

		return 1;
	}

	private static int executeCrossPlatform(CommandSourceStack source) {
		source.sendSuccess(() -> NexusUtils.createServerMessage(
			"🌍 Cross-Platform Status:"
		), false);
		
		source.sendSuccess(() -> Component.literal(GeyserIntegration.getGeyserInfo()), false);
		return 1;
	}

	private static int executeWhitelistAdd(CommandSourceStack source, String playerName) {
		if (!source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_ADMIN)) {
			source.sendFailure(Component.literal("You need admin permissions to use this command"));
			return 0;
		}

		WhitelistManager manager = WhitelistManager.getInstance();
		manager.addPlayerByName(playerName);
		source.sendSuccess(() -> NexusUtils.createSuccessMessage(
			playerName + " added to whitelist!"
		), true);
		return 1;
	}

	private static int executeWhitelistRemove(CommandSourceStack source, String playerName) {
		if (!source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_ADMIN)) {
			source.sendFailure(Component.literal("You need admin permissions to use this command"));
			return 0;
		}

		WhitelistManager manager = WhitelistManager.getInstance();
		manager.removePlayerByName(playerName);
		source.sendSuccess(() -> NexusUtils.createSuccessMessage(
			playerName + " removed from whitelist!"
		), true);
		return 1;
	}

	private static int executeWhitelistList(CommandSourceStack source) {
		WhitelistManager manager = WhitelistManager.getInstance();
		int size = manager.getWhitelistSize();
		source.sendSuccess(() -> NexusUtils.createServerMessage(
			"🔐 Whitelisted Players (" + size + "):"
		), false);

		for (String name : manager.getWhitelistedNames()) {
			source.sendSuccess(() -> Component.literal("  • " + name), false);
		}

		return 1;
	}

	private static int executeWhitelistEnable(CommandSourceStack source) {
		if (!source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_ADMIN)) {
			source.sendFailure(Component.literal("You need admin permissions to use this command"));
			return 0;
		}

		WhitelistManager manager = WhitelistManager.getInstance();
		manager.setWhitelistEnabled(true);
		source.sendSuccess(() -> NexusUtils.createSuccessMessage(
			"Whitelist ENABLED - Only whitelisted players can join"
		), true);
		return 1;
	}

	private static int executeWhitelistDisable(CommandSourceStack source) {
		if (!source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_ADMIN)) {
			source.sendFailure(Component.literal("You need admin permissions to use this command"));
			return 0;
		}

		WhitelistManager manager = WhitelistManager.getInstance();
		manager.setWhitelistEnabled(false);
		source.sendSuccess(() -> NexusUtils.createSuccessMessage(
			"Whitelist DISABLED - All players can join"
		), true);
		return 1;
	}

	private static int executeWhitelistStatus(CommandSourceStack source) {
		WhitelistManager manager = WhitelistManager.getInstance();
		boolean enabled = manager.isWhitelistEnabled();
		int size = manager.getWhitelistSize();

		String status = enabled ? "🔐 ENABLED" : "🌍 DISABLED";
		source.sendSuccess(() -> NexusUtils.createServerMessage(
			"Whitelist Status: " + status + " (" + size + " players)"
		), false);
		return 1;
	}

	private static int executeInfo(CommandSourceStack source) {
		source.sendSuccess(() -> NexusUtils.createServerMessage(
			"Nexus Server v1.0.0 - Have Fun Together! 🎮"
		), false);
		return 1;
	}

	private static int executeTrainHelp(CommandSourceStack source) {
		source.sendSuccess(() -> NexusUtils.createServerMessage(
			"🚂 Train System Commands:"
		), false);
		source.sendSuccess(() -> Component.literal("§f/nexus train spawn <type>§7 - Spawn a train"), false);
		source.sendSuccess(() -> Component.literal("§f/nexus train list§7 - List all active trains"), false);
		source.sendSuccess(() -> Component.literal("§f/nexus train info <uuid>§7 - Get train info"), false);
		source.sendSuccess(() -> Component.literal("§f/nexus train ride <uuid>§7 - Board a passenger train"), false);
		return 1;
	}

	private static int handleTrainCommand(CommandSourceStack source, String[] args) {
		if (source.getPlayer() == null) {
			source.sendFailure(Component.literal("This command can only be run by a player"));
			return 0;
		}
		TrainCommands.handleTrainCommand(source.getPlayer(), args);
		return 1;
	}

	private static int executeEconomyHelp(CommandSourceStack source) {
		if (source.getPlayer() == null) {
			source.sendFailure(Component.literal("This command can only be run by a player"));
			return 0;
		}
		EconomyCommands.handleEconomyCommand(source.getPlayer(), new String[]{});
		return 1;
	}

	private static int handleEconomyCommand(CommandSourceStack source, String[] args) {
		if (source.getPlayer() == null) {
			source.sendFailure(Component.literal("This command can only be run by a player"));
			return 0;
		}
		EconomyCommands.handleEconomyCommand(source.getPlayer(), args);
		return 1;
	}
}
