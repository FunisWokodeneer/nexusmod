package com.nexus.server;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import com.nexus.server.economy.EconomyStorage;
import com.nexus.server.geyser.GeyserIntegration;
import com.nexus.server.trains.TrainSystem;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NexusServer implements ModInitializer {
	public static final String MOD_ID = "nexus";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Autosave every 5 minutes (6000 ticks)
	private static final int AUTOSAVE_INTERVAL_TICKS = 6000;
	private static int autosaveCounter = 0;

	@Override
	public void onInitialize() {
		LOGGER.info("🎮 Nexus Server initializing...");
		
		// Register server lifecycle events
		ServerLifecycleEvents.SERVER_STARTING.register(server -> EconomyStorage.load());
		
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			LOGGER.info("🎊 Nexus Server started! Ready for friends to join!");
		});
		
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			EconomyStorage.save();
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
			
			autosaveCounter++;
			if (autosaveCounter >= AUTOSAVE_INTERVAL_TICKS) {
				autosaveCounter = 0;
				EconomyStorage.save();
			}
		});
		
		// Initialize Geyser integration (if available)
		GeyserIntegration.initializeGeyser();
		
		LOGGER.info("✨ Nexus Server loaded successfully! Have fun!");
	}
}
