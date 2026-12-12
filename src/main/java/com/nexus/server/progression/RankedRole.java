package com.nexus.server.progression;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;

/**
 * Ranked role system (Citizen, Merchant, Entrepreneur, Magnate, etc.)
 */
public class RankedRole {
    public enum Role {
        TRAVELER("Traveler", 0, "Just starting out", "§7"),
        CITIZEN("Citizen", 1000, "Member of society", "§f"),
        MERCHANT("Merchant", 5000, "Professional trader", "§e"),
        ENTREPRENEUR("Entrepreneur", 15000, "Business owner", "§6"),
        MAGNATE("Magnate", 50000, "Economic powerhouse", "§c"),
        OLIGARCH("Oligarch", 150000, "Elite player", "§5"),
        LEGEND("Legend", 500000, "Server legend", "§b");
        
        private final String displayName;
        private final double requiredWealth;
        private final String description;
        private final String colorCode;
        
        Role(String displayName, double requiredWealth, String description, String colorCode) {
            this.displayName = displayName;
            this.requiredWealth = requiredWealth;
            this.description = description;
            this.colorCode = colorCode;
        }
        
        public String getDisplayName() { return displayName; }
        public double getRequiredWealth() { return requiredWealth; }
        public String getDescription() { return description; }
        public String getColorCode() { return colorCode; }
    }
    
    private final UUID playerUUID;
    private Role currentRole;
    private long lastRoleUpdateTime;
    
    public RankedRole(UUID playerUUID) {
        this.playerUUID = playerUUID;
        this.currentRole = Role.TRAVELER;
        this.lastRoleUpdateTime = System.currentTimeMillis();
    }
    
    /**
     * Update role based on wealth
     */
    public Role updateRole(double wealth) {
        Role newRole = Role.TRAVELER;
        
        for (Role role : Role.values()) {
            if (wealth >= role.requiredWealth) {
                newRole = role;
            }
        }
        
        if (newRole != currentRole) {
            currentRole = newRole;
            lastRoleUpdateTime = System.currentTimeMillis();
            return newRole;
        }
        
        return null; // No change
    }
    
    /**
     * Get current role
     */
    public Role getRole() {
        return currentRole;
    }
    
    /**
     * Get role display text
     */
    public String getRoleDisplay() {
        return currentRole.getColorCode() + currentRole.getDisplayName();
    }
    
    /**
     * Get next role info
     */
    public String getNextRoleInfo(double currentWealth) {
        Role current = currentRole;
        
        for (Role role : Role.values()) {
            if (role.ordinal() > current.ordinal()) {
                double needed = role.requiredWealth - currentWealth;
                return String.format(
                    "§7Next: %s%s §7(%s needed)",
                    role.getColorCode(),
                    role.getDisplayName(),
                    formatCurrency(needed)
                );
            }
        }
        
        return "§aYou've reached the maximum role!";
    }
    
    /**
     * Get role bonuses
     */
    public RoleBonus getRoleBonus() {
        return switch (currentRole) {
            case TRAVELER -> new RoleBonus(1.0, 0, 1); // No bonus
            case CITIZEN -> new RoleBonus(1.05, 1, 2); // 5% earning boost, 1 business
            case MERCHANT -> new RoleBonus(1.10, 3, 5); // 10% earning boost, 3 businesses
            case ENTREPRENEUR -> new RoleBonus(1.15, 5, 10); // 15% earning boost, 5 businesses
            case MAGNATE -> new RoleBonus(1.25, 10, 20); // 25% earning boost, 10 businesses
            case OLIGARCH -> new RoleBonus(1.50, 20, 50); // 50% earning boost, 20 businesses
            case LEGEND -> new RoleBonus(2.0, 50, 100); // 2x earning boost, 50 businesses
        };
    }
    
    /**
     * Check if player can afford action
     */
    public boolean canAfford(double cost) {
        return true; // Checks in AccountSystem
    }
    
    /**
     * Role bonuses
     */
    public static class RoleBonus {
        private final double earningMultiplier;
        private final int maxBusinesses;
        private final int maxEmployees;
        
        public RoleBonus(double earningMultiplier, int maxBusinesses, int maxEmployees) {
            this.earningMultiplier = earningMultiplier;
            this.maxBusinesses = maxBusinesses;
            this.maxEmployees = maxEmployees;
        }
        
        public double getEarningMultiplier() { return earningMultiplier; }
        public int getMaxBusinesses() { return maxBusinesses; }
        public int getMaxEmployees() { return maxEmployees; }
    }
    
    private static String formatCurrency(double amount) {
        return String.format("$%.2f", amount);
    }
}
