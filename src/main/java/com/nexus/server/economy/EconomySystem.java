package com.nexus.server.economy;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;

/**
 * Central economy manager
 * Handles player balances, jobs, activities, and income sources
 */
public class EconomySystem {
    private static final EconomySystem INSTANCE = new EconomySystem();
    private final Map<UUID, Double> playerBalances;
    private final Map<UUID, PlayerJobProfile> playerJobs;
    private final Map<String, EconomyActivity> registeredActivities;
    private final List<EconomyBoost> activeBoosts;
    
    private EconomySystem() {
        this.playerBalances = new HashMap<>();
        this.playerJobs = new HashMap<>();
        this.registeredActivities = new HashMap<>();
        this.activeBoosts = new ArrayList<>();
        registerDefaultActivities();
    }
    
    public static EconomySystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * Register all default income-generating activities
     */
    private void registerDefaultActivities() {
        // Mining Activities
        registerActivity("mine_stone", "Stone Mining", JobCategory.MINING, 15, "Mine stone blocks");
        registerActivity("mine_ore", "Ore Mining", JobCategory.MINING, 35, "Mine ore deposits");
        registerActivity("quarry", "Quarrying", JobCategory.MINING, 40, "Large-scale quarrying");
        
        // Farming Activities
        registerActivity("harvest_crops", "Crop Harvesting", JobCategory.FARMING, 20, "Harvest mature crops");
        registerActivity("plant_crops", "Crop Planting", JobCategory.FARMING, 10, "Plant seeds");
        registerActivity("breed_animals", "Animal Breeding", JobCategory.FARMING, 25, "Breed livestock");
        
        // Fishing Activities
        registerActivity("catch_fish", "Fishing", JobCategory.FISHING, 25, "Catch fish");
        registerActivity("deep_sea_fish", "Deep Sea Fishing", JobCategory.FISHING, 40, "Catch rare deep-sea fish");
        registerActivity("aquaculture", "Aquaculture", JobCategory.FISHING, 30, "Manage fish farms");
        
        // Combat Activities
        registerActivity("slay_mobs", "Mob Slaying", JobCategory.COMBAT, 30, "Defeat hostile mobs");
        registerActivity("raid_completion", "Raid Completion", JobCategory.COMBAT, 100, "Complete raid");
        registerActivity("dungeon_crawl", "Dungeon Crawling", JobCategory.COMBAT, 50, "Complete dungeon");
        
        // Crafting Activities
        registerActivity("craft_tools", "Tool Crafting", JobCategory.CRAFTING, 25, "Craft tools");
        registerActivity("craft_armor", "Armor Crafting", JobCategory.CRAFTING, 30, "Craft armor");
        registerActivity("craft_weapons", "Weapon Crafting", JobCategory.CRAFTING, 35, "Craft weapons");
        
        // Smelting
        registerActivity("smelt_ore", "Ore Smelting", JobCategory.SMELTING, 20, "Smelt ore");
        registerActivity("refine_materials", "Material Refining", JobCategory.SMELTING, 35, "Refine materials");
        
        // Brewing
        registerActivity("brew_potions", "Potion Brewing", JobCategory.BREWING, 40, "Brew potions");
        registerActivity("experimental_brew", "Experimental Brewing", JobCategory.BREWING, 60, "Create rare potions");
        
        // Enchanting
        registerActivity("enchant_items", "Item Enchanting", JobCategory.ENCHANTING, 45, "Enchant items");
        registerActivity("high_level_enchant", "Advanced Enchanting", JobCategory.ENCHANTING, 75, "Create rare enchantments");
        
        // Exploration
        registerActivity("explore_region", "Regional Exploration", JobCategory.EXPLORATION, 30, "Explore new regions");
        registerActivity("discover_landmark", "Landmark Discovery", JobCategory.EXPLORATION, 50, "Discover landmark");
        registerActivity("map_region", "Regional Mapping", JobCategory.EXPLORATION, 40, "Map and document region");
        
        // Commerce
        registerActivity("merchant_sale", "Merchant Sale", JobCategory.MERCHANT, 20, "Sell items to players");
        registerActivity("bulk_trade", "Bulk Trading", JobCategory.MERCHANT, 60, "Complete large trade");
        registerActivity("market_trade", "Market Trading", JobCategory.MERCHANT, 35, "Trade in marketplace");
        
        // Construction
        registerActivity("build_structure", "Structure Building", JobCategory.CONSTRUCTION, 50, "Complete building project");
        registerActivity("terraform", "Terraforming", JobCategory.CONSTRUCTION, 40, "Terraform land");
        registerActivity("interior_design", "Interior Design", JobCategory.CONSTRUCTION, 45, "Design interior space");
        
        // Transportation (Trains)
        registerActivity("train_route", "Train Route", JobCategory.TRANSPORTATION, 60, "Complete train route");
        registerActivity("cargo_delivery", "Cargo Delivery", JobCategory.TRANSPORTATION, 40, "Deliver cargo");
        registerActivity("station_work", "Station Work", JobCategory.TRANSPORTATION, 30, "Work at station");
        
        // Entertainment
        registerActivity("host_event", "Event Hosting", JobCategory.BARD, 50, "Host community event");
        registerActivity("performance", "Performance", JobCategory.BARD, 35, "Perform for community");
    }
    
    /**
     * Register an economy activity
     */
    public void registerActivity(String id, String name, JobCategory category, double baseReward, String description) {
        registeredActivities.put(id, new EconomyActivity(id, name, category, baseReward, description));
    }
    
    /**
     * Award player for completing an activity
     */
    public double awardActivity(ServerPlayer player, String activityId) {
        EconomyActivity activity = registeredActivities.get(activityId);
        if (activity == null) return 0;
        
        // Calculate reward with boosts
        double reward = activity.getBaseReward();
        for (EconomyBoost boost : activeBoosts) {
            if (boost.appliesToPlayer(player)) {
                reward *= boost.getMultiplier();
            }
        }
        
        // Add to player balance
        UUID uuid = player.getUUID();
        playerBalances.put(uuid, playerBalances.getOrDefault(uuid, 0.0) + reward);
        
        // Update job profile
        PlayerJobProfile profile = playerJobs.getOrDefault(uuid, new PlayerJobProfile(uuid));
        profile.addActivity(activity);
        playerJobs.put(uuid, profile);
        
        return reward;
    }
    
    /**
     * Get player balance
     */
    public double getBalance(UUID playerUUID) {
        return playerBalances.getOrDefault(playerUUID, 0.0);
    }
    
    /**
     * Set player balance
     */
    public void setBalance(UUID playerUUID, double amount) {
        playerBalances.put(playerUUID, Math.max(0, amount));
    }
    
    /**
     * Add funds to player
     */
    public void addFunds(UUID playerUUID, double amount) {
        setBalance(playerUUID, getBalance(playerUUID) + amount);
    }
    
    /**
     * Remove funds from player
     */
    public boolean withdrawFunds(UUID playerUUID, double amount) {
        double current = getBalance(playerUUID);
        if (current >= amount) {
            setBalance(playerUUID, current - amount);
            return true;
        }
        return false;
    }
    
    /**
     * Move money from one player to another. Returns false (and changes nothing)
     * if the sender can't afford it.
     */
    public boolean transfer(UUID from, UUID to, double amount) {
        if (amount <= 0 || from.equals(to)) return false;
        if (!withdrawFunds(from, amount)) return false;
        addFunds(to, amount);
        return true;
    }
    
    /**
     * Copy of all balances (used for saving)
     */
    public Map<UUID, Double> snapshotBalances() {
        return new HashMap<>(playerBalances);
    }
    
    /**
     * Replace all balances (used when loading a save)
     */
    public void restoreBalances(Map<UUID, Double> balances) {
        playerBalances.clear();
        playerBalances.putAll(balances);
    }
    
    /**
     * Get player job profile
     */
    public PlayerJobProfile getJobProfile(UUID playerUUID) {
        return playerJobs.getOrDefault(playerUUID, new PlayerJobProfile(playerUUID));
    }
    
    /**
     * Get all registered activities
     */
    public Collection<EconomyActivity> getAllActivities() {
        return registeredActivities.values();
    }
    
    /**
     * Get activities by category
     */
    public List<EconomyActivity> getActivitiesByCategory(JobCategory category) {
        List<EconomyActivity> results = new ArrayList<>();
        for (EconomyActivity activity : registeredActivities.values()) {
            if (activity.getCategory() == category) {
                results.add(activity);
            }
        }
        return results;
    }
    
    /**
     * Add an economy boost (event multipliers, promotions, etc.)
     */
    public void addBoost(EconomyBoost boost) {
        activeBoosts.add(boost);
    }
    
    /**
     * Remove a boost
     */
    public void removeBoost(EconomyBoost boost) {
        activeBoosts.remove(boost);
    }
    
    /**
     * Get total players with economy participation
     */
    public int getParticipatingPlayers() {
        return playerJobs.size();
    }
    
    /**
     * Get total currency in circulation
     */
    public double getTotalCurrencyInCirculation() {
        return playerBalances.values().stream().mapToDouble(Double::doubleValue).sum();
    }
}
