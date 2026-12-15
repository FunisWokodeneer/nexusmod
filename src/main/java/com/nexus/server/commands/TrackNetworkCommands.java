package com.nexus.server.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.nexus.server.blocks.NexusBlocks;
import com.nexus.server.tracks.TrackLinker;
import com.nexus.server.tracks.TrackNetwork;
import com.nexus.server.tracks.TrackStamper;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

/**
 * /track (admin only): list, show, remove and re-lay track connections, plus test helpers.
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
				.then(Commands.literal("testpieces").executes(ctx -> testPieces(ctx.getSource())))
				.then(Commands.literal("flip").executes(ctx -> flip(ctx.getSource())))
				.then(Commands.literal("remove")
					.then(Commands.argument("id", IntegerArgumentType.integer(1))
						.executes(ctx -> remove(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "id")))))
				.then(Commands.literal("restamp")
					.then(Commands.argument("id", IntegerArgumentType.integer(1))
						.executes(ctx -> restamp(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "id"))))));
		});
	}

	private static int help(CommandSourceStack src) {
		src.sendSuccess(() -> Component.literal("§b=== Tracks ==="), false);
		src.sendSuccess(() -> Component.literal("§fConnect: §7hold a Nexus Track, SNEAK + right-click one end of a placed straight track, then an end of another."), false);
		src.sendSuccess(() -> Component.literal("§f/track list §7- all connections"), false);
		src.sendSuccess(() -> Component.literal("§f/track show §7- sparkle the paths near you for 10 seconds"), false);
		src.sendSuccess(() -> Component.literal("§f/track remove <id> §7- delete a connection and the blocks it laid"), false);
		src.sendSuccess(() -> Component.literal("§f/track restamp <id> §7- lay any missing blocks again"), false);
		src.sendSuccess(() -> Component.literal("§f/track testpieces §7- place the 8 rail angles in a row to check them"), false);
		src.sendSuccess(() -> Component.literal("§f/track flip §7- mirror the diagonal pieces if curves turn the wrong way"), false);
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
				"§f#%d §7%s §8->§7 %s §8| §e%.1f blocks, %d laid",
				c.id, c.a.describe(), c.b.describe(), c.curve.length, c.placed.size())), false);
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
		TrackNetwork.Connection c = TrackNetwork.get().removeById(id);
		if (c == null) {
			src.sendFailure(Component.literal("No track connection with id " + id));
			return 0;
		}
		int blocks = TrackStamper.unstamp(src.getServer().overworld(), c);
		src.sendSuccess(() -> Component.literal("§aRemoved track #" + id + " and " + blocks + " laid blocks."), true);
		return 1;
	}

	private static int restamp(CommandSourceStack src, int id) {
		TrackNetwork.Connection c = TrackNetwork.get().byId(id);
		if (c == null) {
			src.sendFailure(Component.literal("No track connection with id " + id));
			return 0;
		}
		TrackStamper.Result r = TrackStamper.stamp(src.getServer().overworld(), c);
		src.sendSuccess(() -> Component.literal("§aLaid " + r.placed + " blocks"
			+ (r.blocked > 0 ? " (§e" + r.blocked + " spots still blocked§a)" : "") + "."), true);
		return 1;
	}

	/** Places all 8 rail angles in a row east of the player so the shapes can be checked by eye. */
	private static int testPieces(CommandSourceStack src) {
		ServerPlayer p = src.getPlayer();
		if (p == null) {
			src.sendFailure(Component.literal("Only players can use this"));
			return 0;
		}
		ServerLevel level = (ServerLevel) p.level();
		BlockPos base = p.blockPosition();
		int placed = 0;
		for (int i = 0; i < 8; i++) {
			BlockPos pos = base.offset(2 + 2 * i, 0, 0);
			if (level.getBlockState(pos).isAir()) {
				level.setBlock(pos, NexusBlocks.TRACK.defaultBlockState().setValue(NexusBlocks.ANGLE, i), 3);
				placed++;
			}
		}
		int count = placed;
		src.sendSuccess(() -> Component.literal("§aPlaced " + count + " test pieces in a row to your east."), false);
		src.sendSuccess(() -> Component.literal("§7From the first to the fifth, the rails should turn like a clock hand going clockwise (seen from above): "
			+ "first runs north-south, third runs like '/', fifth runs east-west, seventh runs like '\\'. "
			+ "If they turn the other way, run /track flip."), false);
		return 1;
	}

	private static int flip(CommandSourceStack src) {
		TrackNetwork net = TrackNetwork.get();
		net.setFlipped(!net.isFlipped());
		src.sendSuccess(() -> Component.literal("§aDiagonal mapping is now " + (net.isFlipped() ? "FLIPPED" : "normal")
			+ ". Curves laid from now on use it; run /track remove and reconnect (or /track restamp after clearing) for existing ones."), true);
		return 1;
	}
}
