package com.nexus.server.economy;

import java.util.*;
import net.minecraft.world.phys.Vec3;

/**
 * Player-run business (shops, restaurants, services, market stalls)
 */
public class Business {
    private final UUID businessId;
    private final UUID ownerUUID;
    private String businessName;
    private BusinessType businessType;
    private Vec3 location;
    private double dailyRevenue;
    private double totalRevenue;
    private double operatingCost;
    private long createdTime;
    private long lastCollectedTime;
    private List<Employee> employees;
    private BusinessStatus status;
    private int experienceLevel; // 0-10
    
    public Business(UUID ownerUUID, String businessName, BusinessType businessType, Vec3 location) {
        this.businessId = UUID.randomUUID();
        this.ownerUUID = ownerUUID;
        this.businessName = businessName;
        this.businessType = businessType;
        this.location = location;
        this.dailyRevenue = 0;
        this.totalRevenue = 0;
        this.operatingCost = businessType.getBaseOperatingCost();
        this.createdTime = System.currentTimeMillis();
        this.lastCollectedTime = createdTime;
        this.employees = new ArrayList<>();
        this.status = BusinessStatus.OPERATING;
        this.experienceLevel = 0;
    }
    
    /**
     * Add revenue (from sales)
     */
    public void addRevenue(double amount) {
        dailyRevenue += amount;
        totalRevenue += amount;
    }
    
    /**
     * Collect daily earnings
     */
    public double collectEarnings() {
        double earnings = dailyRevenue - operatingCost;
        
        // Pay employees
        for (Employee emp : employees) {
            earnings -= emp.getDailyWage();
        }
        
        dailyRevenue = 0;
        lastCollectedTime = System.currentTimeMillis();
        
        // Gain experience from business operation
        if (earnings > 0) {
            experienceLevel = Math.min(10, experienceLevel + 1);
        }
        
        return Math.max(0, earnings);
    }
    
    /**
     * Hire an employee
     */
    public void hireEmployee(UUID playerUUID, String position, double dailyWage) {
        employees.add(new Employee(playerUUID, position, dailyWage));
    }
    
    /**
     * Fire an employee
     */
    public boolean fireEmployee(UUID playerUUID) {
        return employees.removeIf(emp -> emp.getPlayerUUID().equals(playerUUID));
    }
    
    /**
     * Get all employees
     */
    public List<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }
    
    /**
     * Get business info
     */
    public String getBusinessInfo() {
        return String.format(
            "§b%s §7(%s)\n§7Owner: §f%s\n§7Today's Revenue: §e$%.2f\n§7Status: §f%s",
            businessName,
            businessType.getDisplayName(),
            ownerUUID.toString().substring(0, 8),
            dailyRevenue,
            status.getDisplayName()
        );
    }
    
    // Getters
    public UUID getBusinessId() { return businessId; }
    public UUID getOwner() { return ownerUUID; }
    public String getBusinessName() { return businessName; }
    public BusinessType getBusinessType() { return businessType; }
    public Vec3 getLocation() { return location; }
    public double getDailyRevenue() { return dailyRevenue; }
    public double getTotalRevenue() { return totalRevenue; }
    public double getOperatingCost() { return operatingCost; }
    public BusinessStatus getStatus() { return status; }
    public int getExperienceLevel() { return experienceLevel; }
    
    public void setStatus(BusinessStatus status) { this.status = status; }
    
    /**
     * Employee record
     */
    public static class Employee {
        private final UUID playerUUID;
        private final String position;
        private final double dailyWage;
        
        public Employee(UUID playerUUID, String position, double dailyWage) {
            this.playerUUID = playerUUID;
            this.position = position;
            this.dailyWage = dailyWage;
        }
        
        public UUID getPlayerUUID() { return playerUUID; }
        public String getPosition() { return position; }
        public double getDailyWage() { return dailyWage; }
    }
}

/**
 * Business types
 */
enum BusinessType {
    MARKET_STALL("Market Stall", 10, "Buy/sell goods at market"),
    RESTAURANT("Restaurant", 50, "Serve food and drinks"),
    SHOP("Shop", 30, "Retail store"),
    TAVERN("Tavern", 40, "Bar and entertainment"),
    CRAFTING_STATION("Crafting Station", 25, "Craft and sell items"),
    FARM("Farm", 20, "Grow and sell crops"),
    FISHING_BUSINESS("Fishing Business", 15, "Catch and sell fish"),
    MINING_OPERATION("Mining Operation", 35, "Mine and process ore"),
    ENCHANTING_SERVICE("Enchanting Service", 45, "Enchant items for customers"),
    TRANSPORTATION("Transportation", 60, "Shipping and logistics"),
    ENTERTAINMENT("Entertainment", 55, "Events and performances"),
    REAL_ESTATE("Real Estate", 70, "Buy/sell property");
    
    private final String displayName;
    private final double baseOperatingCost;
    private final String description;
    
    BusinessType(String displayName, double baseOperatingCost, String description) {
        this.displayName = displayName;
        this.baseOperatingCost = baseOperatingCost;
        this.description = description;
    }
    
    public String getDisplayName() { return displayName; }
    public double getBaseOperatingCost() { return baseOperatingCost; }
    public String getDescription() { return description; }
}

/**
 * Business status
 */
enum BusinessStatus {
    OPERATING("Operating"),
    CLOSED("Closed"),
    UPGRADING("Upgrading"),
    BANKRUPT("Bankrupt");
    
    private final String displayName;
    
    BusinessStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() { return displayName; }
}
