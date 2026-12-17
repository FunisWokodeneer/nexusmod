package com.nexus.server.phone;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * GPS navigation: live directions on the action bar, a particle trail only the walker sees,
 * arrival alerts, and opt-in live location sharing that expires.
 * Directions are a straight line; they do not route around terrain.
 */
public class GpsService {
	private static final long SHARE_MS = 15 * 60 * 1000L;
	private static final double WALK_SPEED = 4.3;
	private static final String[] ARROWS = {"\u2191", "\u2197", "\u2192", "\u2198", "\u2193", "\u2199", "\u2190", "\u2196"};
	private static final String[] TURNS = {"Head straight", "Bear right", "Turn right", "Sharp right",
		"Turn around", "Sharp left", "Turn left", "Bear left"};

	/** Somewhere you can navigate to. Either a fixed place or a friend who is sharing live. */
	public static class Dest {
		public final String label;
		public final PhoneData.Place place;
		public final UUID follow;
		public final boolean hasHeight;

		public Dest(String label, PhoneData.Place place, UUID follow, boolean hasHeight) {
			this.label = label;
			this.place = place;
			this.follow = follow;
			this.hasHeight = hasHeight;
		}
	}

	private static class Trip {
		Dest dest;
		double lastX;
		double lastZ;
		double speed;
	}

	private static final Map<UUID, Trip> trips = new HashMap<>();
	/** sharer -> viewer -> time the share ends */
	private static final Map<UUID, Map<UUID, Long>> shares = new HashMap<>();
	private static final Map<UUID, String> dimensions = new HashMap<>();
	private static int ticks;

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(GpsService::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			UUID id = handler.getPlayer().getUUID();
			trips.remove(id);
			shares.remove(id);
		});
	}

	public static String dimensionOf(UUID id) {
		return dimensions.get(id);
	}

	private static String dimension(ServerPlayer p) {
		return p.level().dimension().toString();
	}

	public static String dimensionName(String dim) {
		if (dim == null || dim.contains("overworld")) return "the Overworld";
		if (dim.contains("the_nether")) return "the Nether";
		if (dim.contains("the_end")) return "the End";
		return "another world";
	}

	public static PhoneData.Place here(ServerPlayer p) {
		return new PhoneData.Place(p.blockPosition().getX(), p.blockPosition().getY(), p.blockPosition().getZ(), dimension(p));
	}

	// ---------- live sharing ----------

	public static void shareLive(ServerPlayer from, String toName) {
		ServerPlayer to = PhoneService.online(PhoneService.server(from), toName);
		if (to == null || to == from) {
			PhoneService.tell(from, "\u00a7cPick another player who is online.");
			return;
		}
		shares.computeIfAbsent(from.getUUID(), k -> new HashMap<>()).put(to.getUUID(), System.currentTimeMillis() + SHARE_MS);
		PhoneService.tell(from, "\u00a7aSharing your live location with \u00a7f" + PhoneService.name(to) + "\u00a7a for 15 minutes. /gps unshare to stop.");
		PhoneService.tell(to, "\u00a7b" + PhoneService.name(from) + " is sharing their live location. \u00a7f/gps to " + PhoneService.name(from));
		PhoneService.ping(to, SoundEvents.AMETHYST_BLOCK_CHIME);
	}

	public static void unshare(ServerPlayer from) {
		boolean any = shares.remove(from.getUUID()) != null;
		PhoneService.tell(from, any ? "\u00a77You stopped sharing your location." : "\u00a77You weren't sharing your location.");
	}

	public static boolean canSee(UUID viewer, UUID sharer) {
		Long until = shares.getOrDefault(sharer, new HashMap<>()).get(viewer);
		return until != null && until > System.currentTimeMillis();
	}

	// ---------- destinations ----------

	/** Live friends first, then saved places, then the latest location each person texted you. */
	public static List<Dest> destinations(ServerPlayer p) {
		List<Dest> list = new ArrayList<>();
		for (ServerPlayer other : PhoneService.server(p).getPlayerList().getPlayers()) {
			if (canSee(p.getUUID(), other.getUUID())) {
				list.add(new Dest(PhoneService.name(other) + " (live)", null, other.getUUID(), true));
			}
		}
		PhoneData data = PhoneData.get();
		for (Map.Entry<String, PhoneData.Place> e : data.places(p.getUUID()).entrySet()) {
			list.add(new Dest(e.getKey(), e.getValue(), null, true));
		}
		for (PhoneData.Chat chat : data.chats(p.getUUID())) {
			Dest pin = pinFrom(p, chat.peer);
			if (pin != null) list.add(pin);
		}
		return list;
	}

	public static Dest pinFrom(ServerPlayer p, UUID sender) {
		List<PhoneData.TextMessage> thread = PhoneData.get().thread(p.getUUID(), sender);
		for (int i = thread.size() - 1; i >= 0; i--) {
			PhoneData.TextMessage m = thread.get(i);
			if (!m.outgoing && m.pin != null) {
				return new Dest(m.fromName + "'s pin", m.pin, null, true);
			}
		}
		return null;
	}

	/** /gps to <player>: their live location if shared, otherwise the last pin they sent. */
	public static void toPlayer(ServerPlayer p, String name) {
		UUID id = PhoneData.get().findByName(name);
		if (id != null && canSee(p.getUUID(), id)) {
			navigate(p, new Dest(PhoneData.get().nameOf(id), null, id, true));
			return;
		}
		Dest pin = id == null ? null : pinFrom(p, id);
		if (pin == null) {
			PhoneService.tell(p, "\u00a7c" + name + " hasn't shared a location with you.");
			return;
		}
		navigate(p, pin);
	}

	public static void toPlace(ServerPlayer p, String name) {
		PhoneData.Place place = PhoneData.get().places(p.getUUID()).get(name);
		if (place == null) {
			PhoneService.tell(p, "\u00a7cYou have no saved place called " + name + ".");
			return;
		}
		navigate(p, new Dest(name, place, null, true));
	}

	public static void toCoords(ServerPlayer p, int x, int z) {
		navigate(p, new Dest(x + ", " + z, new PhoneData.Place(x, 0, z, dimension(p)), null, false));
	}

	public static void save(ServerPlayer p, String name) {
		String clean = name == null ? "" : name.trim().replaceAll("[^A-Za-z0-9_-]+", "_");
		if (clean.isEmpty() || clean.length() > 20) {
			PhoneService.tell(p, "\u00a7cGive the place a name of 1 to 20 letters or numbers.");
			return;
		}
		if (!PhoneData.get().savePlace(p.getUUID(), clean, here(p))) {
			PhoneService.tell(p, "\u00a7cYour saved places are full. Remove one with /gps forget <name>.");
			return;
		}
		PhoneService.tell(p, "\u00a7aSaved this spot as \u00a7f" + clean + "\u00a7a.");
	}

	public static void forget(ServerPlayer p, String name) {
		PhoneService.tell(p, PhoneData.get().forgetPlace(p.getUUID(), name)
			? "\u00a77Removed " + name + "." : "\u00a7cYou have no saved place called " + name + ".");
	}

	// ---------- navigation ----------

	public static void navigate(ServerPlayer p, Dest dest) {
		Trip trip = new Trip();
		trip.dest = dest;
		trip.lastX = p.getX();
		trip.lastZ = p.getZ();
		trips.put(p.getUUID(), trip);
		PhoneService.tell(p, "\u00a7aNavigating to \u00a7f" + dest.label + "\u00a7a. Follow the arrow above your hotbar. /gps stop to end.");
	}

	public static boolean isNavigating(ServerPlayer p) {
		return trips.containsKey(p.getUUID());
	}

	public static void stop(ServerPlayer p) {
		PhoneService.tell(p, trips.remove(p.getUUID()) != null ? "\u00a77Navigation ended." : "\u00a77You're not navigating.");
	}

	private static void tick(MinecraftServer server) {
		if (++ticks % 10 != 0) return;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			dimensions.put(p.getUUID(), dimension(p));
			Trip trip = trips.get(p.getUUID());
			if (trip != null && !guide(server, p, trip)) {
				trips.remove(p.getUUID());
			}
		}
	}

	/** Returns false when the trip is over. */
	private static boolean guide(MinecraftServer server, ServerPlayer p, Trip trip) {
		PhoneData.Place to = trip.dest.place;
		if (trip.dest.follow != null) {
			ServerPlayer friend = PhoneService.online(server, trip.dest.follow);
			if (friend == null || !canSee(p.getUUID(), trip.dest.follow)) {
				PhoneService.tell(p, "\u00a7eLive location is no longer shared. Navigation ended.");
				return false;
			}
			to = here(friend);
		}

		double moved = Math.hypot(p.getX() - trip.lastX, p.getZ() - trip.lastZ);
		trip.lastX = p.getX();
		trip.lastZ = p.getZ();
		// Ignore teleports when estimating speed (the update runs twice a second)
		if (moved < 40) trip.speed = trip.speed * 0.7 + moved * 2 * 0.3;

		if (to.dim != null && !to.dim.equals(dimension(p))) {
			PhoneService.overlay(p, "\u00a7e" + trip.dest.label + " is in " + dimensionName(to.dim) + ". Go there first.");
			return true;
		}

		double dx = to.x + 0.5 - p.getX();
		double dz = to.z + 0.5 - p.getZ();
		double distance = Math.hypot(dx, dz);
		int up = trip.dest.hasHeight ? to.y - p.blockPosition().getY() : 0;

		if (distance <= 5) {
			if (Math.abs(up) <= 8) {
				PhoneService.tell(p, "\u00a7aYou have arrived at \u00a7f" + trip.dest.label + "\u00a7a.");
				PhoneService.ping(p, SoundEvents.AMETHYST_BLOCK_CHIME);
				return false;
			}
			PhoneService.overlay(p, "\u00a7e" + trip.dest.label + " is " + Math.abs(up) + " blocks " + (up > 0 ? "above" : "below") + " you");
			return true;
		}

		// Minecraft yaw: 0 is south and it increases as you turn right
		double target = Math.toDegrees(Math.atan2(-dx, dz));
		double relative = ((target - p.getYRot()) % 360 + 360) % 360;
		int turn = (int) Math.round(relative / 45) % 8;
		long seconds = Math.round(distance / Math.max(trip.speed, WALK_SPEED));
		String eta = seconds < 60 ? seconds + "s" : (seconds / 60) + " min";
		String height = Math.abs(up) > 4 ? " \u00a77(" + Math.abs(up) + (up > 0 ? " up)" : " down)") : "";
		PhoneService.overlay(p, "\u00a7b" + ARROWS[turn] + " \u00a7f" + TURNS[turn] + " \u00a77| \u00a7e" + Math.round(distance)
			+ " blocks \u00a77| " + eta + " \u00a77| \u00a7f" + trip.dest.label + height);

		ServerLevel level = (ServerLevel) p.level();
		for (int i = 2; i <= Math.min(10, (int) distance); i += 2) {
			level.sendParticles(p, ParticleTypes.END_ROD, true, true,
				p.getX() + dx / distance * i, p.getY() + 0.3, p.getZ() + dz / distance * i, 1, 0.0, 0.0, 0.0, 0.0);
		}
		return true;
	}
}
