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
		public transient TrackCurve curve;

		public void rebuild() {
			curve = TrackCurve.compute(a, b);
		}
	}

	private static class Saved {
		int nextId = 1;
		List<Connection> connections = new ArrayList<>();
	}

	private Saved data = new Saved();

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("tracks.json");
	}

	public List<Connection> all() {
		return new ArrayList<>(data.connections);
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

	public boolean remove(int id) {
		return data.connections.removeIf(c -> c.id == id);
	}

	/** Removes every connection that touches this block. Returns how many were removed. */
	public int removeAtBlock(int x, int y, int z) {
		int before = data.connections.size();
		data.connections.removeIf(c ->
			(c.a.x == x && c.a.y == y && c.a.z == z) || (c.b.x == x && c.b.y == y && c.b.z == z));
		return before - data.connections.size();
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
