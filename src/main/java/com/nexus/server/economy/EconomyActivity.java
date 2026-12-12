package com.nexus.server.economy;

/**
 * An individual economy activity that players can complete for rewards
 */
public class EconomyActivity {
    private final String id;
    private final String name;
    private final JobCategory category;
    private final double baseReward;
    private final String description;
    
    public EconomyActivity(String id, String name, JobCategory category, double baseReward, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.baseReward = baseReward;
        this.description = description;
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public JobCategory getCategory() {
        return category;
    }
    
    public double getBaseReward() {
        return baseReward;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return name + " (" + category.getDisplayName() + ") - " + (int)baseReward + " emeralds";
    }
}
