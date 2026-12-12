package com.nexus.server.economy;

/**
 * Job categories for diverse income sources
 */
public enum JobCategory {
    // Transportation
    TRANSPORTATION("🚂 Transportation", 25, 50, "Driver, conductor, logistics"),
    
    // Mining & Harvesting
    MINING("⛏️ Mining & Quarrying", 20, 40, "Mine ore, quarry stone, drilling"),
    FARMING("🌾 Farming & Harvesting", 15, 30, "Farm crops, harvest plants, ranching"),
    FISHING("🎣 Fishing & Aquaculture", 18, 32, "Fish, breed fish, farm aquatic items"),
    
    // Crafting & Production
    CRAFTING("🔨 Crafting & Manufacturing", 25, 45, "Craft items, manufacture goods"),
    SMELTING("🔥 Smelting & Refining", 22, 40, "Smelt ore, refine materials"),
    BREWING("🧪 Brewing & Alchemy", 28, 48, "Brew potions, create elixirs"),
    ENCHANTING("✨ Enchanting & Disenchanting", 30, 50, "Enchant items, extract enchantments"),
    
    // Combat & Security
    COMBAT("⚔️ Combat & Security", 35, 55, "Hunt mobs, defend bases, security work"),
    BOUNTY("💰 Bounty Hunting", 40, 60, "Complete bounties, eliminate threats"),
    
    // Exploration & Discovery
    EXPLORATION("🗺️ Exploration & Discovery", 20, 50, "Explore, map, find artifacts"),
    ARCHAEOLOGY("🏛️ Archaeology & Restoration", 32, 48, "Dig sites, restore artifacts"),
    
    // Trade & Commerce
    MERCHANT("🛍️ Merchant & Trading", 30, 40, "Buy/sell goods, run shops, trade"),
    AUCTIONEER("📢 Auctioneer & Brokerage", 25, 35, "Run auctions, facilitate trades"),
    
    // Building & Services
    CONSTRUCTION("🏗️ Construction & Building", 24, 42, "Build structures, terrain work"),
    LANDSCAPING("🌿 Landscaping & Terraforming", 20, 38, "Landscape, terraform, garden"),
    REAL_ESTATE("🏠 Real Estate & Property", 28, 44, "Buy/sell property, manage rentals"),
    
    // Magic & Specialized
    SCHOLAR("📚 Scholarship & Research", 26, 55, "Research, discover, study"),
    BARD("🎵 Entertainment & Performance", 24, 40, "Perform, entertain, host events"),
    PHILOSOPHER("🤔 Philosophy & Teaching", 22, 50, "Teach, mentor, philosophize");
    
    private final String displayName;
    private final int minEmeralds;
    private final int maxEmeralds;
    private final String description;
    
    JobCategory(String displayName, int minEmeralds, int maxEmeralds, String description) {
        this.displayName = displayName;
        this.minEmeralds = minEmeralds;
        this.maxEmeralds = maxEmeralds;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getMinEmeralds() {
        return minEmeralds;
    }
    
    public int getMaxEmeralds() {
        return maxEmeralds;
    }
    
    public String getDescription() {
        return description;
    }
}
