package com.nexus.server;

import net.minecraft.resources.Identifier;

/**
 * Central registry for all Nexus Server custom content.
 * Manages items, blocks, events, and other registerable content.
 */
public class NexusRegistry {

	/**
	 * Register all custom items
	 */
	public static void registerItems() {
		NexusServer.LOGGER.info("🎁 Registering Nexus items...");
		// Items will be registered here
	}

	/**
	 * Register all custom blocks
	 */
	public static void registerBlocks() {
		NexusServer.LOGGER.info("🧱 Registering Nexus blocks...");
		// Blocks will be registered here
	}

	/**
	 * Register events and mechanics
	 */
	public static void registerEvents() {
		NexusServer.LOGGER.info("🎪 Registering Nexus events...");
		// Events will be registered here
	}

	/**
	 * Helper method to create namespaced identifiers
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(NexusServer.MOD_ID, path);
	}
}
