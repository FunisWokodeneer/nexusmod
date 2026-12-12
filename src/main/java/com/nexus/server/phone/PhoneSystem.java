package com.nexus.server.phone;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/**
 * Central phone system
 * Manages all phone apps and handles commands
 * Compatible with both Java and Bedrock
 */
public class PhoneSystem {
    private static final PhoneSystem INSTANCE = new PhoneSystem();
    private final Map<String, PhoneApp> installedApps;
    private final Map<UUID, String> playerCurrentApp;
    
    private PhoneSystem() {
        this.installedApps = new HashMap<>();
        this.playerCurrentApp = new HashMap<>();
        registerDefaultApps();
    }
    
    public static PhoneSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * Register default apps
     */
    private void registerDefaultApps() {
        registerApp(new BankingApp());
        registerApp(new BusinessApp());
        registerApp(new TrainScheduleApp());
        registerApp(new CargoDeliveryApp());
        registerApp(new GPSApp());
    }
    
    /**
     * Register a phone app
     */
    public void registerApp(PhoneApp app) {
        installedApps.put(app.getAppId(), app);
    }
    
    /**
     * Open phone home screen
     */
    public void openPhone(ServerPlayer player) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b╔═════════════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§b║           📱 NEXUS PHONE         ║"));
        player.sendSystemMessage(Component.literal("§b╠═════════════════════════════════╣"));
        player.sendSystemMessage(Component.literal("§b║ Available Apps:                 ║"));
        player.sendSystemMessage(Component.literal("§b║                                 ║"));
        
        for (PhoneApp app : installedApps.values()) {
            player.sendSystemMessage(Component.literal("§b║ " + app.getDisplayName() + " §7- " + app.description));
        }
        
        player.sendSystemMessage(Component.literal("§b║                                 ║"));
        player.sendSystemMessage(Component.literal("§b║ §7Usage: /phone <app_id> [args]  ║"));
        player.sendSystemMessage(Component.literal("§b║                                 ║"));
        player.sendSystemMessage(Component.literal("§b╚═════════════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
    
    /**
     * Open specific app
     */
    public void openApp(ServerPlayer player, String appId) {
        PhoneApp app = installedApps.get(appId);
        if (app != null) {
            playerCurrentApp.put(player.getUUID(), appId);
            app.openApp(player);
        } else {
            player.sendSystemMessage(Component.literal("§cApp not found: " + appId));
            openPhone(player);
        }
    }
    
    /**
     * Handle phone input
     */
    public void handleInput(ServerPlayer player, String appId, String action, String... args) {
        PhoneApp app = installedApps.get(appId);
        if (app != null) {
            app.handleInput(player, action, args);
        } else {
            player.sendSystemMessage(Component.literal("§cApp not found!"));
        }
    }
    
    /**
     * Get all installed apps
     */
    public Collection<PhoneApp> getInstalledApps() {
        return installedApps.values();
    }
    
    /**
     * Get app by ID
     */
    public PhoneApp getApp(String appId) {
        return installedApps.get(appId);
    }
}
