package com.nexus.server.phone;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/**
 * GPS/Navigation app - map view and routing
 */
public class GPSApp extends PhoneApp {
    
    public GPSApp() {
        super("gps", "GPS Navigator", "Map and navigation", "🗺️");
    }
    
    @Override
    public void openApp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b╔═══════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§b║ 🗺️ GPS Navigator            ║"));
        player.sendSystemMessage(Component.literal("§b╠═══════════════════════════╣"));
        player.sendSystemMessage(Component.literal("§b║ Available Locations:        ║"));
        player.sendSystemMessage(Component.literal("§b║ • Central Hub (0, 64, 0)    ║"));
        player.sendSystemMessage(Component.literal("§b║ • Market District           ║"));
        player.sendSystemMessage(Component.literal("§b║ • Industrial Zone           ║"));
        player.sendSystemMessage(Component.literal("§b╚═══════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
    
    @Override
    public void handleInput(ServerPlayer player, String action, String... args) {
        player.sendSystemMessage(Component.literal("§eGPS: Feature coming soon!"));
    }
}
