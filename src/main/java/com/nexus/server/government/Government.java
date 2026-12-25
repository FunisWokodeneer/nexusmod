package com.nexus.server.government;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.nexus.server.NexusServer;
import com.nexus.server.economy.EconomyStorage;
import com.nexus.server.economy.EconomySystem;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Leader, officials, treasury, government jobs and the spending log. */
public class Government {
	public static final class Job {
		public int id;
		public long pay;
		public String description;
		public String postedBy;
		public String worker;
		public boolean done;
	}

	public static final class State {
		public String leader;
		public Set<String> officials = new HashSet<>();
		public long treasury;
		public long dailyLimit = 500;
		public String spendDay = "";
		public Map<String, Long> spentToday = new HashMap<>();
		public int nextJobId = 1;
		public List<Job> jobs = new ArrayList<>();
		public List<String> log = new ArrayList<>();
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final ZoneId ZONE = ZoneId.of("America/Los_Angeles");
	private static State state = new State();
	// Stays false if the file exists but cannot be read, so it is never overwritten
	private static boolean canSave = true;

	public static State state() {
		return state;
	}

	/** False when government.json is unreadable; money must not move then. */
	public static boolean usable() {
		return canSave;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("government.json");
	}

	public static void load() {
		state = new State();
		canSave = true;
		if (!Files.exists(file())) {
			return;
		}
		try {
			State read = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8), State.class);
			if (read != null) {
				state = read;
			}
		} catch (Exception e) {
			canSave = false;
			NexusServer.LOGGER.error("Could not read government.json; government money is frozen", e);
		}
	}

	public static void save() {
		if (!canSave) {
			return;
		}
		try {
			Files.createDirectories(file().getParent());
			Path tmp = file().resolveSibling("government.json.tmp");
			Files.writeString(tmp, GSON.toJson(state), StandardCharsets.UTF_8);
			Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			NexusServer.LOGGER.error("Could not save government.json", e);
		}
	}

	public static boolean isLeader(UUID id) {
		return id.toString().equals(state.leader);
	}

	public static boolean isOfficial(UUID id) {
		return isLeader(id) || state.officials.contains(id.toString());
	}

	public static void log(String entry) {
		state.log.add(LocalDateTime.now(ZONE).format(DateTimeFormatter.ofPattern("MM-dd HH:mm")) + " " + entry);
		while (state.log.size() > 500) {
			state.log.remove(0);
		}
	}

	public static boolean donate(UUID from, String name, long amount) {
		if (!canSave || !EconomySystem.getInstance().withdrawFunds(from, amount)) {
			return false;
		}
		state.treasury += amount;
		log(name + " donated $" + amount);
		save();
		EconomyStorage.save();
		return true;
	}

	/** Pays from the treasury. Returns null on success, otherwise why it was refused. */
	public static String spend(UUID actor, String actorName, UUID to, String toName, long amount, String reason) {
		if (!canSave) {
			return "Government data could not be read. Check the server log.";
		}
		if (!isOfficial(actor)) {
			return "Only the leader and officials can spend government money.";
		}
		if (actor.equals(to)) {
			return "You can't pay yourself from the treasury.";
		}
		if (amount > state.treasury) {
			return "The treasury only has $" + state.treasury + ".";
		}
		String today = LocalDate.now(ZONE).toString();
		if (!today.equals(state.spendDay)) {
			state.spendDay = today;
			state.spentToday.clear();
		}
		long spent = state.spentToday.getOrDefault(actor.toString(), 0L);
		if (!isLeader(actor) && spent + amount > state.dailyLimit) {
			return "Over your daily limit: $" + Math.max(0, state.dailyLimit - spent) + " left today.";
		}
		state.spentToday.put(actor.toString(), spent + amount);
		state.treasury -= amount;
		EconomySystem.getInstance().addFunds(to, amount);
		log(actorName + " paid " + toName + " $" + amount + ": " + reason);
		save();
		EconomyStorage.save();
		return null;
	}
}
