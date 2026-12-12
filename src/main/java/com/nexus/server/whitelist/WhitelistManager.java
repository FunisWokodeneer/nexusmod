package com.nexus.server.whitelist;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import com.nexus.server.NexusServer;

/**
 * Whitelist Manager for Nexus Server.
 * Manages whitelisted players and allows Life Group buddies to access the server.
 */
public class WhitelistManager {
	private static WhitelistManager instance;
	private final Set<UUID> whitelistedPlayers = new HashSet<>();
	private final Set<String> whitelistedNames = new HashSet<>();
	private boolean whitelistEnabled = false;

	private WhitelistManager() {
		initializeDefaultWhitelist();
	}

	public static synchronized WhitelistManager getInstance() {
		if (instance == null) {
			instance = new WhitelistManager();
		}
		return instance;
	}

	/**
	 * Initialize with default whitelisted players (Life Group members)
	 */
	private void initializeDefaultWhitelist() {
		// Add your Life Group buddies here
		// Format: addPlayer("PlayerName", UUID.fromString("player-uuid"));
		// Or just add names for easier management
		
		NexusServer.LOGGER.info("🔐 Whitelist Manager initialized");
	}

	/**
	 * Add a player to the whitelist by name
	 */
	public void addPlayerByName(String playerName) {
		whitelistedNames.add(playerName.toLowerCase());
		NexusServer.LOGGER.info("✅ Added " + playerName + " to whitelist");
	}

	/**
	 * Add a player to the whitelist by UUID
	 */
	public void addPlayerByUUID(UUID playerUUID) {
		whitelistedPlayers.add(playerUUID);
		NexusServer.LOGGER.info("✅ Added " + playerUUID + " to whitelist");
	}

	/**
	 * Remove a player from the whitelist
	 */
	public void removePlayerByName(String playerName) {
		whitelistedNames.remove(playerName.toLowerCase());
		NexusServer.LOGGER.info("❌ Removed " + playerName + " from whitelist");
	}

	/**
	 * Check if a player is whitelisted by name
	 */
	public boolean isPlayerWhitelisted(String playerName) {
		if (!whitelistEnabled) return true; // If disabled, allow all
		return whitelistedNames.contains(playerName.toLowerCase());
	}

	/**
	 * Check if a player is whitelisted by UUID
	 */
	public boolean isPlayerWhitelisted(UUID playerUUID) {
		if (!whitelistEnabled) return true; // If disabled, allow all
		return whitelistedPlayers.contains(playerUUID);
	}

	/**
	 * Enable or disable the whitelist
	 */
	public void setWhitelistEnabled(boolean enabled) {
		whitelistEnabled = enabled;
		if (enabled) {
			NexusServer.LOGGER.info("🔐 Whitelist ENABLED");
		} else {
			NexusServer.LOGGER.info("🌍 Whitelist DISABLED - All players can join");
		}
	}

	/**
	 * Check if whitelist is enabled
	 */
	public boolean isWhitelistEnabled() {
		return whitelistEnabled;
	}

	/**
	 * Get list of whitelisted player names
	 */
	public Set<String> getWhitelistedNames() {
		return new HashSet<>(whitelistedNames);
	}

	/**
	 * Get count of whitelisted players
	 */
	public int getWhitelistSize() {
		return whitelistedNames.size() + whitelistedPlayers.size();
	}

	/**
	 * Clear all whitelisted players
	 */
	public void clearWhitelist() {
		whitelistedPlayers.clear();
		whitelistedNames.clear();
		NexusServer.LOGGER.info("🗑️ Whitelist cleared");
	}
}
