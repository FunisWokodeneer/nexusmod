package com.nexus.server.tracks;

import net.minecraft.world.phys.Vec3;

/**
 * One end of a track block. A track block runs along an axis, so it has two ends;
 * (dx, dz) points outward from the block through this end.
 * Like a Create track node: a connection always joins one end to another end.
 */
public class TrackEnd {
	public int x, y, z;
	/** Outward direction: (1,0)=east, (-1,0)=west, (0,1)=south, (0,-1)=north */
	public int dx, dz;

	public TrackEnd() {
	}

	public TrackEnd(int x, int y, int z, int dx, int dz) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.dx = dx;
		this.dz = dz;
	}

	public boolean sameBlock(TrackEnd o) {
		return x == o.x && y == o.y && z == o.z;
	}

	public boolean sameEnd(TrackEnd o) {
		return sameBlock(o) && dx == o.dx && dz == o.dz;
	}

	/** Where the rails meet the edge of the block at this end. */
	public Vec3 edgePoint() {
		return new Vec3(x + 0.5 + dx * 0.5, y + 0.1875, z + 0.5 + dz * 0.5);
	}

	public String direction() {
		if (dx > 0) return "east";
		if (dx < 0) return "west";
		if (dz > 0) return "south";
		return "north";
	}

	public String describe() {
		return x + ", " + y + ", " + z + " (" + direction() + " end)";
	}
}
