package com.nexus.server.tracks;

import com.nexus.server.blocks.NexusBlocks;
import com.nexus.server.phone.PhoneService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * How players join track pieces together (like Create):
 * hold a Nexus Track item, SNEAK and right-click one end of a placed straight track block to pick it,
 * then sneak and right-click one end of another straight track block to connect them.
 * The track tool then lays blocks along the curve. Admin only for now.
 */
public class TrackLinker {
	private static final Map<UUID, TrackEnd> selected = new HashMap<>();
	private static final Map<UUID, Integer> showing = new HashMap<>();

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (level.isClientSide() || hand != InteractionHand.MAIN_HAND) {
				return InteractionResult.PASS;
			}
			if (!(player instanceof ServerPlayer sp) || !player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}
			if (player.getItemInHand(hand).getItem() != NexusBlocks.TRACK_ITEM) {
				return InteractionResult.PASS;
			}
			BlockState state = level.getBlockState(hitResult.getBlockPos());
			if (!state.is(NexusBlocks.TRACK)) {
				return InteractionResult.PASS;
			}
			handleClick(sp, (ServerLevel) level, hitResult);
			return InteractionResult.SUCCESS;
		});

		// Breaking a track block (an end or a laid piece) removes the whole connection and its blocks
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (!state.is(NexusBlocks.TRACK) || !(world instanceof ServerLevel level)) {
				return;
			}
			List<TrackNetwork.Connection> removed = TrackNetwork.get().removeAtBlock(pos.getX(), pos.getY(), pos.getZ());
			int blocks = 0;
			for (TrackNetwork.Connection c : removed) {
				blocks += TrackStamper.unstamp(level, c);
			}
			if (!removed.isEmpty() && player instanceof ServerPlayer sp) {
				PhoneService.tell(sp, "§eRemoved " + removed.size() + " track connection" + (removed.size() == 1 ? "" : "s")
					+ " and " + blocks + " laid block" + (blocks == 1 ? "" : "s") + ".");
			}
		});
	}

	private static void handleClick(ServerPlayer p, ServerLevel level, BlockHitResult hit) {
		if (!PhoneService.isAdmin(p)) {
			PhoneService.tell(p, "§cOnly admins can connect tracks for now.");
			return;
		}
		if (level != PhoneService.server(p).overworld()) {
			PhoneService.tell(p, "§cTracks only work in the Overworld for now.");
			return;
		}

		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		int angle = state.getValue(NexusBlocks.ANGLE);
		if (angle != 0 && angle != 4) {
			PhoneService.tell(p, "§cOnly straight track blocks can be connected. That one is part of a curve.");
			return;
		}
		boolean eastWest = angle == 4;

		// Which end did the player click? The half of the block they pointed at.
		Vec3 loc = hit.getLocation();
		int dx = 0;
		int dz = 0;
		if (eastWest) {
			dx = (loc.x - (pos.getX() + 0.5)) < 0 ? -1 : 1;
		} else {
			dz = (loc.z - (pos.getZ() + 0.5)) < 0 ? -1 : 1;
		}
		TrackEnd end = new TrackEnd(pos.getX(), pos.getY(), pos.getZ(), dx, dz);

		TrackNetwork net = TrackNetwork.get();
		TrackEnd first = selected.get(p.getUUID());

		if (first == null) {
			TrackNetwork.Connection existing = net.connectionAt(end);
			if (existing != null) {
				PhoneService.tell(p, String.format("§eThis end is already connected (track #%d, %.1f blocks). "
					+ "Break the block or use /track remove %d to undo it.", existing.id, existing.curve.length, existing.id));
				return;
			}
			selected.put(p.getUUID(), end);
			PhoneService.tell(p, "§aStart picked: §f" + end.describe()
				+ "§a. Now sneak and right-click an end of another track block. (Same end again to cancel.)");
			return;
		}

		if (first.sameEnd(end)) {
			selected.remove(p.getUUID());
			PhoneService.tell(p, "§7Cancelled.");
			return;
		}
		if (!level.getBlockState(new BlockPos(first.x, first.y, first.z)).is(NexusBlocks.TRACK)) {
			selected.remove(p.getUUID());
			PhoneService.tell(p, "§cThe first track block is gone. Start again.");
			return;
		}

		String error = net.validate(first, end);
		if (error != null) {
			PhoneService.tell(p, "§c" + error);
			return;
		}

		TrackNetwork.Connection c = net.add(first, end);
		selected.remove(p.getUUID());
		TrackStamper.Result r = TrackStamper.stamp(level, c);

		String blockedNote = r.blocked > 0
			? String.format(" §e%d spot%s had other blocks in the way: clear them, then run /track restamp %d.",
				r.blocked, r.blocked == 1 ? "" : "s", c.id)
			: "";
		PhoneService.tell(p, String.format("§aConnected! Track #%d: %.1f blocks long, tightest turn %s blocks. Laid %d track blocks.%s",
			c.id, c.curve.length, c.curve.radiusText(), r.placed, blockedNote));
	}

	// ---------- path preview ----------

	/** Shows the saved track paths as sparkles near the player for about 10 seconds. */
	public static void showFor(UUID id) {
		showing.put(id, 200);
	}

	public static void tick(MinecraftServer server) {
		if (showing.isEmpty()) {
			return;
		}
		Iterator<Map.Entry<UUID, Integer>> it = showing.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Integer> entry = it.next();
			int left = entry.getValue() - 1;
			if (left <= 0) {
				it.remove();
				continue;
			}
			entry.setValue(left);
			if (left % 10 != 0) {
				continue;
			}
			ServerPlayer p = PhoneService.online(server, entry.getKey());
			if (p == null) {
				it.remove();
				continue;
			}
			ServerLevel level = (ServerLevel) p.level();
			Vec3 here = p.position();
			for (TrackNetwork.Connection c : TrackNetwork.get().all()) {
				if (c.curve == null) {
					continue;
				}
				for (int i = 0; i < c.curve.points.size(); i += 2) {
					Vec3 pt = c.curve.points.get(i);
					if (pt.distanceToSqr(here) > 48 * 48) {
						continue;
					}
					level.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y + 0.3, pt.z, 1, 0.0, 0.0, 0.0, 0.0);
				}
			}
		}
	}
}
