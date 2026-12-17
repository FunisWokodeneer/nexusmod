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
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Phone data that must survive restarts: known player names (the contact list),
 * text conversations, saved GPS places, and who is a 911 officer.
 * File: config/nexus/phone.json
 */
public class PhoneData {
	private static final PhoneData INSTANCE = new PhoneData();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	/** Sent and received texts kept per player. */
	private static final int MAX_INBOX = 200;
	private static final int MAX_PLACES = 20;
	/** Coordinates written in a text ("10, 64, -20") become a tappable location. */
	private static final Pattern COORDS = Pattern.compile("(-?\\d{1,7}), (-?\\d{1,4}), (-?\\d{1,7})");

	public static PhoneData get() {
		return INSTANCE;
	}

	public static class TextMessage {
		public String fromUuid;
		public String fromName;
		public String body;
		public long time;
		public boolean read;
		/** True for the sender's own copy. */
		public boolean outgoing;
		public String toUuid;
		public Place pin;

		public String peer() {
			return outgoing ? toUuid : fromUuid;
		}
	}

	public static class Place {
		public int x;
		public int y;
		public int z;
		public String dim;

		public Place(int x, int y, int z, String dim) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.dim = dim;
		}
	}

	/** One conversation, as shown in the Messages list. */
	public static class Chat {
		public UUID peer;
		public TextMessage last;
		public int unread;
	}

	private static class Saved {
		Map<String, String> names = new HashMap<>();
		Map<String, List<TextMessage>> inbox = new HashMap<>();
		List<String> officers = new ArrayList<>();
		Map<String, Map<String, Place>> places = new HashMap<>();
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

	/** Stores the message for the receiver and a copy for the sender. */
	public void addText(UUID to, UUID from, String fromName, String body) {
		Place pin = null;
		Matcher m = COORDS.matcher(body);
		if (m.find()) {
			pin = new Place(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
				Integer.parseInt(m.group(3)), GpsService.dimensionOf(from));
		}
		store(to, to, from, fromName, body, pin, false);
		store(from, to, from, fromName, body, pin, true);
	}

	private void store(UUID owner, UUID to, UUID from, String fromName, String body, Place pin, boolean outgoing) {
		TextMessage m = new TextMessage();
		m.fromUuid = from.toString();
		m.toUuid = to.toString();
		m.fromName = fromName;
		m.body = body;
		m.pin = pin;
		m.time = System.currentTimeMillis();
		m.outgoing = outgoing;
		m.read = outgoing;

		List<TextMessage> list = data.inbox.computeIfAbsent(owner.toString(), k -> new ArrayList<>());
		list.add(m);
		while (list.size() > MAX_INBOX) {
			list.remove(0);
		}
	}

	private List<TextMessage> box(UUID id) {
		return data.inbox.getOrDefault(id.toString(), new ArrayList<>());
	}

	/** Conversations, newest first. */
	public List<Chat> chats(UUID me) {
		Map<String, Chat> byPeer = new LinkedHashMap<>();
		for (TextMessage m : box(me)) {
			if (m.peer() == null) continue;
			Chat c = byPeer.computeIfAbsent(m.peer(), k -> new Chat());
			c.peer = UUID.fromString(m.peer());
			c.last = m;
			if (!m.read) c.unread++;
		}
		List<Chat> list = new ArrayList<>(byPeer.values());
		list.sort((a, b) -> Long.compare(b.last.time, a.last.time));
		return list;
	}

	public List<TextMessage> thread(UUID me, UUID peer) {
		List<TextMessage> list = new ArrayList<>();
		for (TextMessage m : box(me)) {
			if (peer.toString().equals(m.peer())) list.add(m);
		}
		return list;
	}

	public void markRead(UUID me, UUID peer) {
		for (TextMessage m : thread(me, peer)) {
			m.read = true;
		}
	}

	/** Has the peer opened everything I sent them? */
	public boolean peerHasRead(UUID me, UUID peer) {
		for (TextMessage m : thread(peer, me)) {
			if (!m.read) return false;
		}
		return true;
	}

	public int unread(UUID id) {
		int n = 0;
		for (TextMessage m : box(id)) {
			if (!m.read) n++;
		}
		return n;
	}

	public static String when(long time) {
		ZoneId zone = ZoneId.of("America/Los_Angeles");
		ZonedDateTime t = Instant.ofEpochMilli(time).atZone(zone);
		boolean today = t.toLocalDate().equals(ZonedDateTime.now(zone).toLocalDate());
		return t.format(DateTimeFormatter.ofPattern(today ? "h:mm a" : "MMM d", Locale.US));
	}

	public void setLastTexter(UUID to, UUID from) {
		lastTexter.put(to, from);
	}

	public UUID lastTexter(UUID to) {
		return lastTexter.get(to);
	}

	// ---------- saved places ----------

	public Map<String, Place> places(UUID id) {
		return data.places.getOrDefault(id.toString(), new LinkedHashMap<>());
	}

	/** Returns false if the player already has the maximum number of places. */
	public boolean savePlace(UUID id, String name, Place place) {
		Map<String, Place> mine = data.places.computeIfAbsent(id.toString(), k -> new LinkedHashMap<>());
		if (!mine.containsKey(name) && mine.size() >= MAX_PLACES) return false;
		mine.put(name, place);
		return true;
	}

	public boolean forgetPlace(UUID id, String name) {
		Map<String, Place> mine = data.places.get(id.toString());
		return mine != null && mine.remove(name) != null;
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
				if (s.places == null) s.places = new HashMap<>();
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
