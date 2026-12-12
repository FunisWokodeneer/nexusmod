package com.nexus.server.phone;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/**
 * Train schedule app - view and book trains
 */
public class TrainScheduleApp extends PhoneApp {
    
    public TrainScheduleApp() {
        super("trains", "Train Schedule", "View and book trains", "🚂");
    }
    
    @Override
    public void openApp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b╔═══════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§b║ 🚂 Train Schedule           ║"));
        player.sendSystemMessage(Component.literal("§b╠═══════════════════════════╣"));
        player.sendSystemMessage(Component.literal("§b║ Available Trains:           ║"));
        player.sendSystemMessage(Component.literal("§b║ • Metro (5 min arrival)     ║"));
        player.sendSystemMessage(Component.literal("§b║ • Express (10 min arrival)  ║"));
        player.sendSystemMessage(Component.literal("§b║ • Cargo (varies)            ║"));
        player.sendSystemMessage(Component.literal("§b╚═══════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
    
    @Override
    public void handleInput(ServerPlayer player, String action, String... args) {
        player.sendSystemMessage(Component.literal("§eTrains: Feature coming soon!"));
    }
}
