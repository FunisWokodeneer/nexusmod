package com.nexus.server.transit;

import com.nexus.server.commands.CommandSuggest;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.nexus.server.NexusServer;
import com.nexus.server.tracks.TrackNetwork;
import com.nexus.server.tracks.TrackPath;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** Stations, lines and the trains that run them on the Nexus tracks. */
public class TransitService {
	private static final class Data {
		/** Station name to the track block {x, y, z} it stands on. */
		Map<String, int[]> stations = new TreeMap<>();
		/** Line name to its stations in order. */
		Map<String, List<String>> lines = new TreeMap<>();
	}

	private record Route(String signature, TrackPath path, double[] stops) { }

	private static final class Run {
		Route route;
		double s;
		double speed;
		int dir = 1;
		int next = 1;
		int wait = 300;
		final List<ArmorStand> cars = new ArrayList<>();
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final double CRUISE = 8.0;
	private static final double ACCEL = 2.0;
	private static final double CAR_SPACING = 2.6;
	private static final double Y_OFFSET = -1.45;

	private static Data data = new Data();
	private static boolean canSave = true;
	private static final Map<String, Run> RUNS = new HashMap<>();
	private static final Set<UUID> CAR_IDS = new HashSet<>();
	private static int checkTimer = 0;

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTING.register(server -> load());
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			RUNS.values().forEach(TransitService::hide);
			RUNS.clear();
		});
		ServerTickEvents.END_SERVER_TICK.register(TransitService::tick);
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
			CAR_IDS.contains(entity.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
			CAR_IDS.contains(entity.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);
		commands();
	}

	public static List<String> stationNames() {
		return new ArrayList<>(data.stations.keySet());
	}

	public static List<String> lineNames() {
		return new ArrayList<>(data.lines.keySet());
	}

	/** One line of text about a line: its stops and where its train is. */
	public static String describe(String line) {
		List<String> stops = data.lines.getOrDefault(line, List.of());
		String text = line + ": " + (stops.isEmpty() ? "no stops yet" : String.join(" - ", stops));
		Run run = RUNS.get(line);
		if (run != null && run.next >= 0 && run.next < stops.size()) {
			if (run.wait > 0 && run.next - run.dir >= 0 && run.next - run.dir < stops.size() && run.speed == 0) {
				text += " (leaving for " + stops.get(run.next) + " in " + (run.wait / 20) + "s)";
			} else {
				text += " (next stop " + stops.get(run.next) + ")";
			}
		}
		return text;
	}

	// ----- saving -----

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("transit.json");
	}

	private static void load() {
		data = new Data();
		canSave = true;
		if (!Files.exists(file())) {
			return;
		}
		try {
			Data read = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8), Data.class);
			if (read != null) {
				data = read;
			}
		} catch (Exception e) {
			canSave = false;
			NexusServer.LOGGER.error("Could not read transit.json; it will not be overwritten", e);
		}
	}

	private static void save() {
		if (!canSave) {
			return;
		}
		try {
			Files.createDirectories(file().getParent());
			Path tmp = file().resolveSibling("transit.json.tmp");
			Files.writeString(tmp, GSON.toJson(data), StandardCharsets.UTF_8);
			Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			NexusServer.LOGGER.error("Could not save transit.json", e);
		}
	}

	// ----- routes -----

	private static String key(int x, int y, int z) {
		return x + "," + y + "," + z;
	}

	/** The connections to ride from one track block to another, or null if there is no way. */
	private static List<TrackNetwork.Connection> leg(String from, String to, Set<Integer> used) {
		Map<String, List<TrackNetwork.Connection>> found = new HashMap<>();
		found.put(from, new ArrayList<>());
		Deque<String> queue = new ArrayDeque<>(List.of(from));
		while (!queue.isEmpty()) {
			String at = queue.poll();
			if (at.equals(to)) {
				return found.get(at);
			}
			for (TrackNetwork.Connection c : TrackNetwork.get().all()) {
				String a = key(c.a.x, c.a.y, c.a.z);
				String b = key(c.b.x, c.b.y, c.b.z);
				String other = a.equals(at) ? b : b.equals(at) ? a : null;
				if (other == null || used.contains(c.id) || found.containsKey(other)) {
					continue;
				}
				List<TrackNetwork.Connection> way = new ArrayList<>(found.get(at));
				way.add(c);
				found.put(other, way);
				queue.add(other);
			}
		}
		return null;
	}

	/** Joins the curves through all stops into one path, or null if a gap exists. */
	private static Route route(List<String> stops) {
		if (stops.size() < 2) {
			return null;
		}
		List<Vec3> points = new ArrayList<>();
		double[] at = new double[stops.size()];
		Set<Integer> used = new LinkedHashSet<>();
		double length = 0;
		for (int i = 1; i < stops.size(); i++) {
			int[] from = data.stations.get(stops.get(i - 1));
			int[] to = data.stations.get(stops.get(i));
			if (from == null || to == null) {
				return null;
			}
			String here = key(from[0], from[1], from[2]);
			List<TrackNetwork.Connection> way = leg(here, key(to[0], to[1], to[2]), used);
			if (way == null || way.isEmpty()) {
				return null;
			}
			for (TrackNetwork.Connection c : way) {
				used.add(c.id);
				boolean forward = key(c.a.x, c.a.y, c.a.z).equals(here);
				List<Vec3> part = new ArrayList<>(c.curve.points);
				if (!forward) {
					Collections.reverse(part);
				}
				for (Vec3 p : part) {
					if (!points.isEmpty()) {
						length += p.distanceTo(points.get(points.size() - 1));
					}
					points.add(p);
				}
				here = forward ? key(c.b.x, c.b.y, c.b.z) : key(c.a.x, c.a.y, c.a.z);
			}
			at[i] = length;
		}
		return new Route(used + "|" + stops, new TrackPath(points), at);
	}

	// ----- running -----

	private static void tick(MinecraftServer server) {
		if (--checkTimer <= 0) {
			checkTimer = 40;
			refresh();
		}
		ServerLevel level = server.overworld();
		if (level == null) {
			return;
		}
		for (Map.Entry<String, Run> e : RUNS.entrySet()) {
			move(level, e.getKey(), e.getValue());
			draw(level, e.getValue());
		}
	}

	/** Starts, restarts or removes trains when lines or tracks change. */
	private static void refresh() {
		Map<String, Route> wanted = new HashMap<>();
		for (Map.Entry<String, List<String>> line : data.lines.entrySet()) {
			Route r = route(line.getValue());
			if (r != null) {
				wanted.put(line.getKey(), r);
			}
		}
		RUNS.entrySet().removeIf(e -> {
			Route r = wanted.get(e.getKey());
			if (r != null && r.signature().equals(e.getValue().route.signature())) {
				return false;
			}
			hide(e.getValue());
			return true;
		});
		wanted.forEach((name, r) -> RUNS.computeIfAbsent(name, n -> {
			Run run = new Run();
			run.route = r;
			return run;
		}));
	}

	private static void move(ServerLevel level, String line, Run run) {
		if (run.wait > 0) {
			run.wait--;
			return;
		}
		double target = run.route.stops()[run.next];
		double remaining = Math.abs(target - run.s);
		double wanted = Math.min(CRUISE, Math.sqrt(2 * ACCEL * remaining) + 0.4);
		run.speed = Math.min(wanted, run.speed + ACCEL / 20.0);
		if (remaining > run.speed / 20.0) {
			run.s += run.dir * run.speed / 20.0;
			return;
		}
		run.s = target;
		run.speed = 0;
		run.wait = 300;
		int here = run.next;
		run.next += run.dir;
		if (run.next < 0 || run.next >= run.route.stops().length) {
			run.dir = -run.dir;
			run.next += 2 * run.dir;
		}
		List<String> stops = data.lines.get(line);
		if (stops == null || here >= stops.size() || run.next >= stops.size()) {
			return;
		}
		Vec3 pos = run.route.path().positionAt(run.s);
		for (ServerPlayer p : level.players()) {
			if (p.position().distanceTo(pos) < 12) {
				p.sendSystemMessage(Component.literal("\u00a7b" + line + " line: " + stops.get(here)
					+ ". Next stop: " + stops.get(run.next) + "."), true);
			}
		}
	}

	private static void hide(Run run) {
		for (ArmorStand car : run.cars) {
			CAR_IDS.remove(car.getUUID());
			car.discard();
		}
		run.cars.clear();
	}

	/** The timetable always runs; the cars only exist where the world is loaded. */
	private static void draw(ServerLevel level, Run run) {
		TrackPath path = run.route.path();
		Vec3[] places = new Vec3[3];
		for (int i = 0; i < places.length; i++) {
			places[i] = path.positionAtExtended(run.s - run.dir * i * CAR_SPACING);
			if (!level.isPositionEntityTicking(BlockPos.containing(places[i]))) {
				hide(run);
				return;
			}
		}
		if (run.cars.stream().anyMatch(c -> c.isRemoved())) {
			hide(run);
		}
		if (run.cars.isEmpty()) {
			for (int i = 0; i < places.length; i++) {
				ArmorStand stand = EntityTypes.ARMOR_STAND.create(level, EntitySpawnReason.COMMAND);
				if (stand == null) {
					return;
				}
				stand.setInvisible(true);
				stand.setNoGravity(true);
				stand.setSilent(true);
				stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(i == 0 ? Items.IRON_BLOCK : Items.DIAMOND_BLOCK));
				stand.snapTo(places[i].x, places[i].y + Y_OFFSET, places[i].z, 0f, 0f);
				level.addFreshEntity(stand);
				CAR_IDS.add(stand.getUUID());
				run.cars.add(stand);
			}
		}
		for (int i = 0; i < run.cars.size(); i++) {
			run.cars.get(i).snapTo(places[i].x, places[i].y + Y_OFFSET, places[i].z,
				path.yawAt(run.s - run.dir * i * CAR_SPACING), 0f);
		}
	}

	// ----- commands -----

	private static int say(CommandSourceStack s, String text) {
		s.sendSystemMessage(Component.literal(text));
		return 1;
	}

	private static RequiredArgumentBuilder<CommandSourceStack, String> name(String key, java.util.function.Supplier<List<String>> options) {
		return argument(key, StringArgument.word()).suggests(CommandSuggest.of(options));
	}

	private static void commands() {
		CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> {
			dispatcher.register(literal("station")
				.then(literal("list").executes(c -> say(c.getSource(), "Stations: " + String.join(", ", stationNames()))))
				.then(literal("add").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(name("name", List::of)
					.executes(c -> addStation(c.getSource(), StringArgument.getString(c, "name")))))
				.then(literal("remove").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(name("name", TransitService::stationNames)
					.executes(c -> {
						String n = StringArgument.getString(c, "name");
						if (data.stations.remove(n) == null) {
							return say(c.getSource(), "\u00a7cNo station called " + n + ".");
						}
						data.lines.values().forEach(stops -> stops.remove(n));
						save();
						return say(c.getSource(), "\u00a7aRemoved station " + n + ".");
					}))));
			dispatcher.register(literal("line")
				.then(literal("list").executes(c -> {
					if (data.lines.isEmpty()) {
						return say(c.getSource(), "There are no lines yet.");
					}
					lineNames().forEach(n -> say(c.getSource(), describe(n)));
					return 1;
				}))
				.then(literal("create").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(name("line", List::of).executes(c -> {
					String n = StringArgument.getString(c, "line");
					if (data.lines.putIfAbsent(n, new ArrayList<>()) != null) {
						return say(c.getSource(), "\u00a7cThat line already exists.");
					}
					save();
					return say(c.getSource(), "\u00a7aCreated line " + n + ". Now add its stops in order.");
				})))
				.then(literal("remove").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(name("line", TransitService::lineNames).executes(c -> {
					String n = StringArgument.getString(c, "line");
					if (data.lines.remove(n) == null) {
						return say(c.getSource(), "\u00a7cNo line called " + n + ".");
					}
					save();
					return say(c.getSource(), "\u00a7aRemoved line " + n + ".");
				})))
				.then(literal("addstop").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(name("line", TransitService::lineNames)
					.then(name("station", TransitService::stationNames).executes(c -> addStop(c.getSource(),
						StringArgument.getString(c, "line"), StringArgument.getString(c, "station")))))));
		});
	}

	private static int addStation(CommandSourceStack s, String name) {
		if (data.stations.containsKey(name)) {
			return say(s, "\u00a7cThat station already exists.");
		}
		Vec3 here = s.getPosition();
		int[] best = null;
		double bestDistance = 4.0;
		for (TrackNetwork.Connection c : TrackNetwork.get().all()) {
			for (int[] block : new int[][] {{c.a.x, c.a.y, c.a.z}, {c.b.x, c.b.y, c.b.z}}) {
				double d = here.distanceTo(new Vec3(block[0] + 0.5, block[1], block[2] + 0.5));
				if (d < bestDistance) {
					best = block;
					bestDistance = d;
				}
			}
		}
		if (best == null) {
			return say(s, "\u00a7cStand on the track block at the end of a connection, then try again.");
		}
		data.stations.put(name, best);
		save();
		return say(s, "\u00a7aAdded station " + name + ".");
	}

	private static int addStop(CommandSourceStack s, String line, String station) {
		List<String> stops = data.lines.get(line);
		if (stops == null || !data.stations.containsKey(station)) {
			return say(s, "\u00a7cCheck the line and station names.");
		}
		if (stops.contains(station)) {
			return say(s, "\u00a7cThat line already stops there.");
		}
		List<String> longer = new ArrayList<>(stops);
		longer.add(station);
		if (longer.size() > 1 && route(longer) == null) {
			return say(s, "\u00a7cNo connected track from " + stops.get(stops.size() - 1) + " to " + station + ".");
		}
		stops.add(station);
		save();
		return say(s, "\u00a7aAdded " + station + " to " + line + ".");
	}
}
