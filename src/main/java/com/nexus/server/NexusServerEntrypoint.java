package com.nexus.server;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

/**
 * Server-side only entry point for Nexus Server.
 * Handles server lifecycle events, player interactions, and game logic.
 */
public class NexusServerEntrypoint implements DedicatedServerModInitializer {
	@Override
	public void onInitializeServer() {
		registerServerEvents();
	}

	public static void registerServerEvents() {
		// Server tick events for recurring server-side logic
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			// Server tick logic will go here
		});
		
		// Player block break events for custom mechanics
		PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
			// Custom block break logic
			return true;
		});
		
		NexusServer.LOGGER.info("✨ Nexus Server events registered");
	}
}
