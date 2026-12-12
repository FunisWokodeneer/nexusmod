package com.nexus.server.phone;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/**
 * Base phone app class
 * Apps work on both Java and Bedrock editions
 */
public abstract class PhoneApp {
    protected String appName;
    protected String appId;
    protected String description;
    protected String icon;
    
    public PhoneApp(String appId, String appName, String description, String icon) {
        this.appId = appId;
        this.appName = appName;
        this.description = description;
        this.icon = icon;
    }
    
    /**
     * Open app for player
     */
    public abstract void openApp(ServerPlayer player);
    
    /**
     * Handle app interaction
     */
    public abstract void handleInput(ServerPlayer player, String action, String... args);
    
    /**
     * Get app display name
     */
    public String getDisplayName() {
        return icon + " " + appName;
    }
    
    /**
     * Send formatted message to player
     */
    protected void sendAppMessage(ServerPlayer player, String title, String... lines) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b╔═══════════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§b║ " + icon + " " + title));
        player.sendSystemMessage(Component.literal("§b╠═══════════════════════════════╣"));
        
        for (String line : lines) {
            player.sendSystemMessage(Component.literal("§b║ " + line));
        }
        
        player.sendSystemMessage(Component.literal("§b╚═══════════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
    
    public String getAppId() { return appId; }
    public String getAppName() { return appName; }
    public String getIcon() { return icon; }
}
