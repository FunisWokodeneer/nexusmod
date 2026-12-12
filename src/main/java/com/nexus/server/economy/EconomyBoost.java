package com.nexus.server.economy;

import net.minecraft.server.level.ServerPlayer;
import java.util.*;

/**
 * Economy boost - temporary multipliers for events, promotions, etc.
 */
public class EconomyBoost {
    private final String name;
    private final double multiplier;
    private final long startTime;
    private final long duration; // milliseconds
    private final Set<UUID> affectedPlayers; // null = all players
    private final JobCategory category; // null = all categories
    
    public EconomyBoost(String name, double multiplier, long durationMs) {
        this(name, multiplier, durationMs, null, null);
    }
    
    public EconomyBoost(String name, double multiplier, long durationMs, JobCategory category) {
        this(name, multiplier, durationMs, category, null);
    }
    
    public EconomyBoost(String name, double multiplier, long durationMs, JobCategory category, Set<UUID> affectedPlayers) {
        this.name = name;
        this.multiplier = multiplier;
        this.startTime = System.currentTimeMillis();
        this.duration = durationMs;
        this.category = category;
        this.affectedPlayers = affectedPlayers;
    }
    
    /**
     * Check if boost is still active
     */
    public boolean isActive() {
        return System.currentTimeMillis() - startTime < duration;
    }
    
    /**
     * Check if boost applies to player
     */
    public boolean appliesToPlayer(ServerPlayer player) {
        if (affectedPlayers != null && !affectedPlayers.contains(player.getUUID())) {
            return false;
        }
        return isActive();
    }
    
    /**
     * Get remaining time
     */
    public long getRemainingTime() {
        long remaining = duration - (System.currentTimeMillis() - startTime);
        return Math.max(0, remaining);
    }
    
    /**
     * Get boost info
     */
    public String getBoostInfo() {
        long remaining = getRemainingTime();
        String categoryStr = category != null ? category.getDisplayName() : "All Jobs";
        return String.format(
            "§b%s §7(%sx multiplier) - §f%s §7- Ends in §f%dm",
            name,
            multiplier,
            categoryStr,
            remaining / 60000
        );
    }
    
    public String getName() {
        return name;
    }
    
    public double getMultiplier() {
        return multiplier;
    }
}
