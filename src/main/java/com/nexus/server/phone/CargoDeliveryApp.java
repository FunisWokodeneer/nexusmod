package com.nexus.server.phone;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/**
 * Cargo delivery app - order and track deliveries
 */
public class CargoDeliveryApp extends PhoneApp {
    
    public CargoDeliveryApp() {
        super("cargo", "Cargo Delivery", "Order and track packages", "📦");
    }
    
    @Override
    public void openApp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b╔═══════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§b║ 📦 Cargo Delivery           ║"));
        player.sendSystemMessage(Component.literal("§b╠═══════════════════════════╣"));
        player.sendSystemMessage(Component.literal("§b║ Create delivery orders and  ║"));
        player.sendSystemMessage(Component.literal("§b║ track packages in real-time ║"));
        player.sendSystemMessage(Component.literal("§b╚═══════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
    
    @Override
    public void handleInput(ServerPlayer player, String action, String... args) {
        player.sendSystemMessage(Component.literal("§eCargo: Feature coming soon!"));
    }
}
