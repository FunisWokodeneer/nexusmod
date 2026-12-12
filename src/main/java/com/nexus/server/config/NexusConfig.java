package com.nexus.server.config;

/**
 * Central configuration for Nexus Server.
 * Handles all tunable parameters for gameplay balance and features.
 */
public class NexusConfig {

	// Progression Settings
	public static final int BASE_XP_FOR_LEVEL = 100;
	public static final int MAX_PLAYER_LEVEL = 100;
	public static final double XP_MULTIPLIER = 1.0;

	// Playstyle Settings
	public static final int PLAYSTYLE_UPGRADE_REQUIREMENT = 500; // XP needed to upgrade
	public static final int MAX_PLAYSTYLE_LEVEL = 10;

	// Community Goal Settings
	public static final int GOAL_COMPLETION_REWARD = 1000; // XP reward for all players
	public static final int MAX_ACTIVE_GOALS = 5;

	// Event Settings
	public static final int EVENT_CHECK_INTERVAL = 12000; // Ticks between event checks
	public static final double EVENT_CHANCE_PER_CHECK = 0.15; // 15% chance per check
	public static final int MIN_EVENT_DURATION = 400; // Minimum ticks
	public static final int MAX_EVENT_DURATION = 2400; // Maximum ticks

	// Protection Settings
	public static final boolean GRIEFING_PROTECTION_ENABLED = true;
	public static final boolean PVP_ENABLED = true;
	public static final int CLAIM_RADIUS = 32; // Blocks

	// Performance Settings
	public static final int TICK_RATE_LIMIT = 20; // 20 ticks per second
	public static final int MAX_LOADED_CHUNKS = 1000;

	// Feature Toggles
	public static final boolean ENABLE_PLAYSTYLES = true;
	public static final boolean ENABLE_EVENTS = true;
	public static final boolean ENABLE_COMMUNITY_GOALS = true;
	public static final boolean ENABLE_PROGRESSION = true;

	/**
	 * Load configuration from file (placeholder for future implementation)
	 */
	public static void loadConfig() {
		// TODO: Load from YAML or JSON config file
	}

	/**
	 * Save configuration to file (placeholder for future implementation)
	 */
	public static void saveConfig() {
		// TODO: Save to YAML or JSON config file
	}

	/**
	 * Reset configuration to defaults
	 */
	public static void resetToDefaults() {
		// All values are already set as defaults
	}
}
