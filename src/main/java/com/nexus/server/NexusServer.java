package com.nexus.server;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import com.nexus.server.geyser.GeyserIntegration;
import com.nexus.server.trains.TrainSystem;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NexusServer implements ModInitializer {
	public static final String MOD_ID = "nexus";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("🎮 Nexus Server initializing...");
		
		// Register server lifecycle events
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			LOGGER.info("🎊 Nexus Server started! Ready for friends to join!");
		});
		
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			LOGGER.info("👋 Nexus Server shutting down...");
		});
		
		// Initialize core systems
		NexusRegistry.registerItems();
		NexusRegistry.registerBlocks();
		NexusRegistry.registerEvents();
		com.nexus.server.commands.NexusCommands.registerCommands();
		
		// Initialize Train System
		TrainSystem.getInstance();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.overworld() != null) {
				TrainSystem.getInstance().tick(server.overworld());
			}
		});
		
		// Initialize Geyser integration (if available)
		GeyserIntegration.initializeGeyser();
		
		LOGGER.info("✨ Nexus Server loaded successfully! Have fun!");
	}
}
