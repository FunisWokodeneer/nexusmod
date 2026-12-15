package com.nexus.server.tracks;

import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.List;

/**
 * A track curve measured by distance travelled, so trains can ride it smoothly.
 *
 * Trains should NOT hop from point to point. Instead each train keeps one number:
 * how far along the curve it is (in blocks). Every tick that number grows by
 * speed / 20, and the train's position and facing come from this class.
 * Cars behind the front simply use a smaller distance, so they follow the same
 * curve and turn smoothly. The curve is sampled finely (about every third of a block).
 */
public class TrackPath {
	private final List<Vec3> pts;
	private final double[] cumulative;
	public final double length;

	public TrackPath(List<Vec3> points) {
		this.pts = points;
		this.cumulative = new double[points.size()];
		for (int i = 1; i < points.size(); i++) {
			cumulative[i] = cumulative[i - 1] + points.get(i).distanceTo(points.get(i - 1));
		}
		this.length = cumulative[cumulative.length - 1];
	}

	/** Exact position after travelling s blocks from the start (clamped to the ends). */
	public Vec3 positionAt(double s) {
		if (s <= 0) return pts.get(0);
		if (s >= length) return pts.get(pts.size() - 1);

		int idx = Arrays.binarySearch(cumulative, s);
		if (idx >= 0) {
			return pts.get(idx);
		}
		int hi = -idx - 1; // first sample beyond s
		int lo = hi - 1;
		double span = cumulative[hi] - cumulative[lo];
		double t = span < 1e-9 ? 0 : (s - cumulative[lo]) / span;
		return pts.get(lo).lerp(pts.get(hi), t);
	}

	/**
	 * Like positionAt, but past either end it carries on in a straight line.
	 * (The ends of a curve always point straight out of their track block.)
	 * Lets the back cars of a train sit properly while the front is at the very end.
	 */
	public Vec3 positionAtExtended(double s) {
		if (s < 0) {
			return pts.get(0).add(headingAt(0).scale(s));
		}
		if (s > length) {
			return pts.get(pts.size() - 1).add(headingAt(length).scale(s - length));
		}
		return positionAt(s);
	}

	/** Direction of travel at s, smoothed over half a block each way. */
	public Vec3 headingAt(double s) {
		Vec3 d = positionAt(s + 0.25).subtract(positionAt(s - 0.25));
		if (d.lengthSqr() < 1e-9) {
			return new Vec3(0, 0, 1);
		}
		return d.normalize();
	}

	/** Minecraft yaw (degrees) for facing along the track at s. */
	public float yawAt(double s) {
		Vec3 h = headingAt(Math.max(0, Math.min(length, s)));
		return (float) Math.toDegrees(Math.atan2(-h.x, h.z));
	}
}
