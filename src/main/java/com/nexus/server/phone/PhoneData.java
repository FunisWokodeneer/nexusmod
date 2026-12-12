package com.nexus.server.phone;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Phone data that must survive restarts: known player names (the contact list),
 * text message inboxes, and who is a 911 officer.
 * File: config/nexus/phone.json
 */
public class PhoneData {
	private static final PhoneData INSTANCE = new PhoneData();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final int MAX_INBOX = 40;

	public static PhoneData get() {
		return INSTANCE;
	}

	public static class TextMessage {
		public String fromUuid;
		public String fromName;
		public String body;
		public long time;
		public boolean read;
	}

	private static class Saved {
		Map<String, String> names = new HashMap<>();
		Map<String, List<TextMessage>> inbox = new HashMap<>();
		List<String> officers = new ArrayList<>();
	}

	private Saved data = new Saved();
	private final Map<UUID, UUID> lastTexter = new HashMap<>();

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("phone.json");
	}

	// ---------- contacts ----------

	public void rememberPlayer(UUID id, String name) {
		data.names.put(id.toString(), name);
	}

	public String nameOf(UUID id) {
		return data.names.getOrDefault(id.toString(), "Unknown");
	}

	public UUID findByName(String name) {
		for (Map.Entry<String, String> e : data.names.entrySet()) {
			if (e.getValue().equalsIgnoreCase(name)) {
				try {
					return UUID.fromString(e.getKey());
				} catch (IllegalArgumentException ignored) {
				}
			}
		}
		return null;
	}

	public List<String> knownNames() {
		List<String> names = new ArrayList<>(data.names.values());
		names.sort(String.CASE_INSENSITIVE_ORDER);
		return names;
	}

	// ---------- texts ----------

	public void addText(UUID to, UUID from, String fromName, String body) {
		TextMessage m = new TextMessage();
		m.fromUuid = from.toString();
		m.fromName = fromName;
		m.body = body;
		m.time = System.currentTimeMillis();
		m.read = false;

		List<TextMessage> list = data.inbox.computeIfAbsent(to.toString(), k -> new ArrayList<>());
		list.add(m);
		while (list.size() > MAX_INBOX) {
			list.remove(0);
		}
	}

	public List<TextMessage> inboxOf(UUID id) {
		return new ArrayList<>(data.inbox.getOrDefault(id.toString(), new ArrayList<>()));
	}

	public int unread(UUID id) {
		int n = 0;
		for (TextMessage m : data.inbox.getOrDefault(id.toString(), new ArrayList<>())) {
			if (!m.read) n++;
		}
		return n;
	}

	public void markAllRead(UUID id) {
		for (TextMessage m : data.inbox.getOrDefault(id.toString(), new ArrayList<>())) {
			m.read = true;
		}
	}

	public void setLastTexter(UUID to, UUID from) {
		lastTexter.put(to, from);
	}

	public UUID lastTexter(UUID to) {
		return lastTexter.get(to);
	}

	// ---------- 911 officers ----------

	public boolean isOfficer(UUID id) {
		return data.officers.contains(id.toString());
	}

	public void setOfficer(UUID id, boolean officer) {
		String s = id.toString();
		if (officer && !data.officers.contains(s)) {
			data.officers.add(s);
		} else if (!officer) {
			data.officers.remove(s);
		}
	}

	// ---------- saving ----------

	public void load() {
		Path path = file();
		if (!Files.exists(path)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			Saved s = GSON.fromJson(reader, Saved.class);
			if (s != null) {
				if (s.names == null) s.names = new HashMap<>();
				if (s.inbox == null) s.inbox = new HashMap<>();
				if (s.officers == null) s.officers = new ArrayList<>();
				data = s;
			}
			NexusServer.LOGGER.info("Loaded phone data ({} contacts)", data.names.size());
		} catch (Exception e) {
			NexusServer.LOGGER.error("Could not load phone.json (file left untouched)", e);
		}
	}

	public void save() {
		Path path = file();
		Path tmp = path.resolveSibling("phone.json.tmp");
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
			NexusServer.LOGGER.error("Could not save phone.json", e);
		}
	}
}
