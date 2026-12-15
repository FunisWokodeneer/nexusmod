package com.nexus.server.tracks;

import com.nexus.server.blocks.NexusBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Lays track blocks along a curve so it can be seen, and takes them away again.
 * Each block along the curve gets the rail angle (in 22.5 degree steps) closest to
 * the direction the curve is heading there.
 */
public class TrackStamper {

	public static class Result {
		public int placed;
		/** Spots where another block was in the way, left empty */
		public int blocked;
	}

	/** Rail angle state (0-7) for a direction of travel. */
	public static int angleState(Vec3 heading) {
		// Degrees clockwise from north (-Z), folded into 0..180 because a rail has no front or back
		double theta = Math.toDegrees(Math.atan2(heading.x, -heading.z));
		theta = ((theta % 180.0) + 180.0) % 180.0;
		int idx = (int) Math.round(theta / 22.5) % 8;
		if (TrackNetwork.get().isFlipped()) {
			idx = (8 - idx) % 8;
		}
		return idx;
	}

	public static Result stamp(ServerLevel level, TrackNetwork.Connection c) {
		Result res = new Result();
		List<Vec3> pts = c.curve.points;
		int n = pts.size();

		int i = 0;
		while (i < n) {
			// Collect the run of curve points that fall inside one block column
			int cx = (int) Math.floor(pts.get(i).x);
			int cz = (int) Math.floor(pts.get(i).z);
			int j = i;
			double sumY = 0;
			int count = 0;
			while (j < n && (int) Math.floor(pts.get(j).x) == cx && (int) Math.floor(pts.get(j).z) == cz) {
				sumY += pts.get(j).y;
				count++;
				j++;
			}
			int first = i;
			int last = j - 1;
			i = j;

			// The two end blocks are already there
			if ((cx == c.a.x && cz == c.a.z) || (cx == c.b.x && cz == c.b.z)) {
				continue;
			}

			Vec3 before = pts.get(Math.max(0, first - 1));
			Vec3 after = pts.get(Math.min(n - 1, last + 1));
			Vec3 heading = after.subtract(before);

			int by = (int) Math.floor(sumY / count - 0.1875 + 1e-6);
			BlockPos pos = new BlockPos(cx, by, cz);
			BlockState existing = level.getBlockState(pos);

			if (existing.is(NexusBlocks.TRACK)) {
				continue; // already laid (for example by a re-run)
			}
			if (!existing.isAir()) {
				res.blocked++;
				continue;
			}

			level.setBlock(pos, NexusBlocks.TRACK.defaultBlockState()
				.setValue(NexusBlocks.ANGLE, angleState(heading)), 3);
			c.placed.add(new int[]{cx, by, cz});
			res.placed++;
		}
		return res;
	}

	/** Removes the blocks this connection laid (only if they are still track blocks). */
	public static int unstamp(ServerLevel level, TrackNetwork.Connection c) {
		int removed = 0;
		for (int[] p : c.placed) {
			BlockPos pos = new BlockPos(p[0], p[1], p[2]);
			if (level.getBlockState(pos).is(NexusBlocks.TRACK)) {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
				removed++;
			}
		}
		c.placed.clear();
		return removed;
	}
}
