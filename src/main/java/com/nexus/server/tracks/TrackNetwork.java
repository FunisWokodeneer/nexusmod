package com.nexus.server.tracks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.nexus.server.NexusServer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * All track connections on the server (Overworld only for now).
 * Saved to config/nexus/tracks.json. The curves are rebuilt from the saved ends on load.
 */
public class TrackNetwork {
	private static final TrackNetwork INSTANCE = new TrackNetwork();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	// Limits so nobody builds an impossible or absurd track
	public static final double MAX_LENGTH = 96.0;
	public static final double MIN_RADIUS = 4.0;
	public static final double MAX_SLOPE = 0.5;

	public static TrackNetwork get() {
		return INSTANCE;
	}

	public static class Connection {
		public int id;
		public TrackEnd a;
		public TrackEnd b;
		/** Blocks the track tool laid along this curve, as {x, y, z} */
		public List<int[]> placed = new ArrayList<>();
		public transient TrackCurve curve;
		public transient TrackPath path;

		public void rebuild() {
			if (placed == null) {
				placed = new ArrayList<>();
			}
			curve = TrackCurve.compute(a, b);
			path = new TrackPath(curve.points);
		}

		/** True if this block is one of the two end blocks or a block laid along the curve. */
		public boolean touches(int x, int y, int z) {
			if ((a.x == x && a.y == y && a.z == z) || (b.x == x && b.y == y && b.z == z)) {
				return true;
			}
			for (int[] p : placed) {
				if (p[0] == x && p[1] == y && p[2] == z) {
					return true;
				}
			}
			return false;
		}
	}

	private static class Saved {
		int nextId = 1;
		boolean flipped = false;
		List<Connection> connections = new ArrayList<>();
	}

	private Saved data = new Saved();

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("tracks.json");
	}

	/**
	 * Whether the diagonal pieces are mirrored. If the test pieces (/track testpieces)
	 * turn the wrong way round, an admin runs /track flip once to correct curves.
	 */
	public boolean isFlipped() {
		return data.flipped;
	}

	public void setFlipped(boolean flipped) {
		data.flipped = flipped;
	}

	public List<Connection> all() {
		return new ArrayList<>(data.connections);
	}

	public Connection byId(int id) {
		for (Connection c : data.connections) {
			if (c.id == id) {
				return c;
			}
		}
		return null;
	}

	public Connection connectionAt(TrackEnd end) {
		for (Connection c : data.connections) {
			if (c.a.sameEnd(end) || c.b.sameEnd(end)) {
				return c;
			}
		}
		return null;
	}

	/** Returns an error message if these two ends can't be joined, or null if they can. */
	public String validate(TrackEnd a, TrackEnd b) {
		if (a.sameBlock(b)) {
			return "Pick two different track blocks.";
		}
		if (connectionAt(a) != null) {
			return "The first end already has a connection.";
		}
		if (connectionAt(b) != null) {
			return "That end already has a connection.";
		}
		TrackCurve curve = TrackCurve.compute(a, b);
		if (curve.length > MAX_LENGTH) {
			return String.format("Too long (%.0f blocks, maximum %.0f).", curve.length, MAX_LENGTH);
		}
		if (curve.minRadius < MIN_RADIUS) {
			return String.format("Too sharp: the tightest turn is %s blocks, the minimum is %.0f. "
				+ "Try ends that face each other, or move them further apart.", curve.radiusText(), MIN_RADIUS);
		}
		if (curve.maxSlope > MAX_SLOPE) {
			return String.format("Too steep (%.2f blocks up per block along, maximum %.2f).", curve.maxSlope, MAX_SLOPE);
		}
		return null;
	}

	public Connection add(TrackEnd a, TrackEnd b) {
		Connection c = new Connection();
		c.id = data.nextId++;
		c.a = a;
		c.b = b;
		c.rebuild();
		data.connections.add(c);
		return c;
	}

	/** Removes a connection from the list and returns it (so its blocks can be cleaned up), or null. */
	public Connection removeById(int id) {
		Connection c = byId(id);
		if (c != null) {
			data.connections.remove(c);
		}
		return c;
	}

	/** Removes every connection that uses this block and returns them. */
	public List<Connection> removeAtBlock(int x, int y, int z) {
		List<Connection> removed = new ArrayList<>();
		Iterator<Connection> it = data.connections.iterator();
		while (it.hasNext()) {
			Connection c = it.next();
			if (c.touches(x, y, z)) {
				removed.add(c);
				it.remove();
			}
		}
		return removed;
	}

	public void load() {
		Path path = file();
		if (!Files.exists(path)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			Saved s = GSON.fromJson(reader, Saved.class);
			if (s != null) {
				if (s.connections == null) s.connections = new ArrayList<>();
				for (Connection c : s.connections) {
					c.rebuild();
				}
				data = s;
			}
			NexusServer.LOGGER.info("Loaded {} track connections", data.connections.size());
		} catch (Exception e) {
			NexusServer.LOGGER.error("Could not load tracks.json (file left untouched)", e);
		}
	}

	public void save() {
		Path path = file();
		Path tmp = path.resolveSibling("tracks.json.tmp");
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
				GSON.toJson(data, writer);
			}
			try {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			NexusServer.LOGGER.error("Could not save tracks.json", e);
		}
	}
}
