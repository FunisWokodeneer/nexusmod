package com.nexus.server.economy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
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
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Saves and loads player balances so they survive server restarts.
 * File: config/nexus/economy.json (player UUID -> balance)
 */
public class EconomyStorage {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexus").resolve("economy.json");
	}

	public static void load() {
		Path path = file();
		if (!Files.exists(path)) {
			NexusServer.LOGGER.info("No saved economy data yet, starting fresh");
			return;
		}

		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			Map<String, Double> raw = GSON.fromJson(reader, new TypeToken<Map<String, Double>>() {}.getType());
			Map<UUID, Double> balances = new HashMap<>();
			if (raw != null) {
				for (Map.Entry<String, Double> entry : raw.entrySet()) {
					try {
						balances.put(UUID.fromString(entry.getKey()), entry.getValue());
					} catch (IllegalArgumentException e) {
						NexusServer.LOGGER.warn("Skipping bad UUID in economy.json: {}", entry.getKey());
					}
				}
			}
			EconomySystem.getInstance().restoreBalances(balances);
			NexusServer.LOGGER.info("Loaded {} player balances", balances.size());
		} catch (Exception e) {
			NexusServer.LOGGER.error("Could not load economy.json (balances NOT loaded, file left untouched)", e);
		}
	}

	public static void save() {
		Path path = file();
		Path tmp = path.resolveSibling("economy.json.tmp");

		Map<String, Double> raw = new HashMap<>();
		for (Map.Entry<UUID, Double> entry : EconomySystem.getInstance().snapshotBalances().entrySet()) {
			raw.put(entry.getKey().toString(), entry.getValue());
		}

		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
				GSON.toJson(raw, writer);
			}
			try {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			NexusServer.LOGGER.error("Could not save economy.json", e);
		}
	}
}
