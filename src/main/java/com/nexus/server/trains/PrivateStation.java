package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;

/**
 * Private station - player/company-owned, restricted access
 */
public class PrivateStation extends Station {
    private UUID ownerUUID;
    private final Set<UUID> whitelist;
    private boolean isPublic;
    private double constructionCost;
    private double currentBalance;
    
    public PrivateStation(String name, double x, double y, double z, ServerPlayer owner) {
        super(name, StationType.PRIVATE, x, y, z);
        this.ownerUUID = owner.getUUID();
        this.whitelist = new HashSet<>();
        this.whitelist.add(owner.getUUID());
        this.isPublic = false;
        this.constructionCost = 5000;
        this.currentBalance = 0;
    }
    
    /**
     * Get station owner
     */
    public UUID getOwner() {
        return ownerUUID;
    }
    
    /**
     * Add player to whitelist
     */
    public void addToWhitelist(UUID playerUUID) {
        whitelist.add(playerUUID);
    }
    
    /**
     * Remove player from whitelist
     */
    public void removeFromWhitelist(UUID playerUUID) {
        if (!playerUUID.equals(ownerUUID)) {
            whitelist.remove(playerUUID);
        }
    }
    
    /**
     * Check if player is whitelisted
     */
    public boolean isWhitelisted(UUID playerUUID) {
        return whitelist.contains(playerUUID);
    }
    
    /**
     * Get all whitelisted players
     */
    public Set<UUID> getWhitelist() {
        return new HashSet<>(whitelist);
    }
    
    /**
     * Toggle public access
     */
    public void setPublic(boolean pub) {
        this.isPublic = pub;
    }
    
    /**
     * Check if station is public
     */
    public boolean isPublicAccess() {
        return isPublic;
    }
    
    /**
     * Add funds to station (from revenue)
     */
    public void addFunds(double amount) {
        this.currentBalance += amount;
    }
    
    /**
     * Get station balance
     */
    public double getBalance() {
        return currentBalance;
    }
    
    /**
     * Withdraw funds from station
     */
    public boolean withdraw(double amount) {
        if (currentBalance >= amount) {
            currentBalance -= amount;
            return true;
        }
        return false;
    }
    
    @Override
    public boolean canAccess(ServerPlayer player) {
        if (isPublic) {
            return true;
        }
        return isWhitelisted(player.getUUID());
    }
    
    @Override
    public String getDisplayInfo() {
        return String.format(
            "§c%s (Private Station)\n§7Owner: §f%s\n§7Balance: §e$%.0f\n§7Access: §f%s",
            name,
            ownerUUID.toString().substring(0, 8),
            currentBalance,
            isPublic ? "Public" : "Whitelist"
        );
    }
    
    @Override
    public String toString() {
        return name + " (PRIVATE) - Owner: " + ownerUUID.toString().substring(0, 8);
    }
}
