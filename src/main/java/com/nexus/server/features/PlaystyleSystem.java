package com.nexus.server.features;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Playstyle System - Players choose how they want to play and get rewards for it.
 * 
 * Playstyles represent different ways to have fun:
 * - Explorer: Find rare structures, discover hidden caves, uncover treasure
 * - Builder: Construct amazing structures, unlock special building materials
 * - Fighter: Defeat mobs and bosses, conquer combat challenges
 * - Collector: Find rare items, complete collections, become a legend
 */
public class PlaystyleSystem {
	public enum Playstyle {
		EXPLORER("🗺️ Explorer", "Discover hidden treasures and rare structures"),
		BUILDER("🏗️ Builder", "Create amazing architecture and unlock special materials"),
		FIGHTER("⚔️ Fighter", "Defeat mobs and conquer challenges"),
		COLLECTOR("🎁 Collector", "Find and collect rare items");

		private final String displayName;
		private final String description;

		Playstyle(String displayName, String description) {
			this.displayName = displayName;
			this.description = description;
		}

		public String getDisplayName() {
			return this.displayName;
		}

		public String getDescription() {
			return this.description;
		}
	}

	private static final Map<UUID, Playstyle> playerPlaystyles = new HashMap<>();
	private static final Map<UUID, Integer> playstyleLevel = new HashMap<>();

	public static void choosePlaystyle(UUID playerId, Playstyle playstyle) {
		playerPlaystyles.put(playerId, playstyle);
		playstyleLevel.put(playerId, 1);
	}

	public static Playstyle getPlayerPlaystyle(UUID playerId) {
		return playerPlaystyles.get(playerId);
	}

	public static int getPlaystyleLevel(UUID playerId) {
		return playstyleLevel.getOrDefault(playerId, 0);
	}

	public static void upgradePlaystyle(UUID playerId) {
		if (playerPlaystyles.containsKey(playerId)) {
			playstyleLevel.put(playerId, getPlaystyleLevel(playerId) + 1);
		}
	}

	public static boolean hasPlaystyle(UUID playerId, Playstyle playstyle) {
		return playerPlaystyles.getOrDefault(playerId, null) == playstyle;
	}

	public static String getPlaystyleBonuses(Playstyle playstyle) {
		return switch (playstyle) {
			case EXPLORER -> "💎 Increased rare ore drops, faster cave finding";
			case BUILDER -> "🎨 Faster block placement, special building materials";
			case FIGHTER -> "⚡ Increased damage, better mob drops";
			case COLLECTOR -> "📦 Doubled rare item drop rate";
		};
	}
}
