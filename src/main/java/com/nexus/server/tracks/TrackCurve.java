package com.nexus.server.tracks;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A smooth curve joining two track ends (a cubic Bezier).
 * Each end pulls the curve straight out of its block first, so the track
 * leaves and enters every block in line with it, then bends smoothly between.
 */
public class TrackCurve {
	public final List<Vec3> points;
	/** Total length in blocks */
	public final double length;
	/** Radius of the tightest turn in blocks (infinity for a straight line) */
	public final double minRadius;
	/** Steepest slope: blocks of height per block of distance */
	public final double maxSlope;

	private TrackCurve(List<Vec3> points, double length, double minRadius, double maxSlope) {
		this.points = points;
		this.length = length;
		this.minRadius = minRadius;
		this.maxSlope = maxSlope;
	}

	public static TrackCurve compute(TrackEnd a, TrackEnd b) {
		Vec3 p0 = a.edgePoint();
		Vec3 p3 = b.edgePoint();
		double dist = p0.distanceTo(p3);
		double k = Math.max(1.5, dist * 0.4);

		// Control points: leave A along its outward direction, arrive at B along its outward direction
		Vec3 p1 = p0.add(a.dx * k, 0, a.dz * k);
		Vec3 p2 = p3.add(b.dx * k, 0, b.dz * k);

		int n = Math.max(8, (int) Math.ceil(dist * 3));
		List<Vec3> pts = new ArrayList<>(n + 1);
		for (int i = 0; i <= n; i++) {
			double t = (double) i / n;
			double u = 1 - t;
			double w0 = u * u * u;
			double w1 = 3 * u * u * t;
			double w2 = 3 * u * t * t;
			double w3 = t * t * t;
			// Height eases from A's height to B's height (flat at both ends)
			pts.add(new Vec3(
				w0 * p0.x + w1 * p1.x + w2 * p2.x + w3 * p3.x,
				(w0 + w1) * p0.y + (w2 + w3) * p3.y,
				w0 * p0.z + w1 * p1.z + w2 * p2.z + w3 * p3.z));
		}

		double length = 0;
		double maxSlope = 0;
		for (int i = 1; i <= n; i++) {
			Vec3 d = pts.get(i).subtract(pts.get(i - 1));
			length += d.length();
			double h = Math.hypot(d.x, d.z);
			if (h > 1e-6) {
				maxSlope = Math.max(maxSlope, Math.abs(d.y) / h);
			}
		}

		// Tightest turn: biggest change of direction per block travelled
		double maxCurvature = 0;
		for (int i = 1; i < n; i++) {
			Vec3 v1 = pts.get(i).subtract(pts.get(i - 1));
			Vec3 v2 = pts.get(i + 1).subtract(pts.get(i));
			double h1 = Math.hypot(v1.x, v1.z);
			double h2 = Math.hypot(v2.x, v2.z);
			if (h1 < 1e-6 || h2 < 1e-6) {
				continue;
			}
			double cos = (v1.x * v2.x + v1.z * v2.z) / (h1 * h2);
			cos = Math.max(-1.0, Math.min(1.0, cos));
			double angle = Math.acos(cos);
			double ds = (h1 + h2) / 2;
			maxCurvature = Math.max(maxCurvature, angle / ds);
		}
		double minRadius = maxCurvature < 1e-9 ? Double.POSITIVE_INFINITY : 1.0 / maxCurvature;

		return new TrackCurve(pts, length, minRadius, maxSlope);
	}

	public String radiusText() {
		return Double.isInfinite(minRadius) ? "straight" : String.format("%.1f", minRadius);
	}
}
