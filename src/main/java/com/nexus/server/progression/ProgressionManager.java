package com.nexus.server.progression;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages all player progression data across the server.
 * Singleton pattern to ensure only one instance manages progression.
 */
public class ProgressionManager {
	private static ProgressionManager instance;
	private final Map<UUID, PlayerProgress> playerProgress = new HashMap<>();

	private ProgressionManager() {
	}

	public static synchronized ProgressionManager getInstance() {
		if (instance == null) {
			instance = new ProgressionManager();
		}
		return instance;
	}

	public PlayerProgress getOrCreatePlayer(UUID playerId) {
		return this.playerProgress.computeIfAbsent(playerId, PlayerProgress::new);
	}

	public PlayerProgress getPlayerProgress(UUID playerId) {
		return this.playerProgress.get(playerId);
	}

	public void removePlayer(UUID playerId) {
		this.playerProgress.remove(playerId);
	}

	public int getTotalPlayersProgressed() {
		return this.playerProgress.size();
	}
}
