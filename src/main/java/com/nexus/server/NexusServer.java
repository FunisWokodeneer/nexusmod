package com.nexus.server;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.nexus.server.blocks.NexusBlocks;
import com.nexus.server.commands.EarningCommands;
import com.nexus.server.commands.GpsCommands;
import com.nexus.server.commands.PhoneCommands;
import com.nexus.server.commands.TrackNetworkCommands;
import com.nexus.server.economy.EarningService;
import com.nexus.server.economy.EconomyStorage;
import com.nexus.server.geyser.GeyserIntegration;
import com.nexus.server.government.Government;
import com.nexus.server.government.GovernmentCommands;
import com.nexus.server.phone.CallManager;
import com.nexus.server.phone.GpsService;
import com.nexus.server.phone.PhoneData;
import com.nexus.server.phone.PhoneItem;
import com.nexus.server.phone.PhoneService;
import com.nexus.server.signs.SignService;
import com.nexus.server.tracks.TestTrain;
import com.nexus.server.tracks.TrackLinker;
import com.nexus.server.tracks.TrackNetwork;
import com.nexus.server.trains.TrainSystem;
import com.nexus.server.transit.TransitService;
import net.minecraft.server.level.ServerPlayer;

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
		
		// Custom blocks and items must be registered first
		NexusBlocks.register();
		
		// Register server lifecycle events
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			EconomyStorage.load();
			EarningService.load();
			PhoneData.get().load();
			TrackNetwork.get().load();
			SignService.load();
			Government.load();
		});
		
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			LOGGER.info("🎊 Nexus Server started! Ready for friends to join!");
		});
		
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			TestTrain.stopAll();
			EconomyStorage.save();
			EarningService.save();
			PhoneData.get().save();
			TrackNetwork.get().save();
			LOGGER.info("👋 Nexus Server shutting down...");
		});
		
		// Phone: remember players (contact list), welcome new players, end calls on disconnect
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.getPlayer();
			String name = player.getName().getString();
			boolean firstJoin = !PhoneData.get().knownNames().contains(name);
			PhoneData.get().rememberPlayer(player.getUUID(), name);
			if (firstJoin) {
				PhoneItem.give(player);
			}
			PhoneService.notifyUnread(player);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
			CallManager.get().handleDisconnect(handler.getPlayer().getUUID(), server));
		
		// Initialize core systems
		NexusRegistry.registerItems();
		NexusRegistry.registerBlocks();
		NexusRegistry.registerEvents();
		com.nexus.server.commands.NexusCommands.registerCommands();
		PhoneCommands.register();
		GpsCommands.register();
		GpsService.register();
		PhoneItem.register();
		TrackNetworkCommands.register();
		TrackLinker.register();
		SignService.register();
		GovernmentCommands.register();
		TransitService.register();
		TestTrain.register();
		EarningService.register();
		EarningCommands.register();
		
		// Initialize Train System
		TrainSystem.getInstance();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.overworld() != null) {
				TrainSystem.getInstance().tick(server.overworld());
			}
			
			CallManager.get().tick(server);
			TrackLinker.tick(server);
			TestTrain.tick();
			
			autosaveCounter++;
			if (autosaveCounter >= AUTOSAVE_INTERVAL_TICKS) {
				autosaveCounter = 0;
				EconomyStorage.save();
				EarningService.save();
				PhoneData.get().save();
				TrackNetwork.get().save();
			}
		});
		
		// Initialize Geyser integration (if available)
		GeyserIntegration.initializeGeyser();
		
		LOGGER.info("✨ Nexus Server loaded successfully! Have fun!");
	}
}
