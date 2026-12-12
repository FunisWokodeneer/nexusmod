package com.nexus.server.economy;

import java.util.*;

/**
 * Player's job profile tracking their activities and earnings
 */
public class PlayerJobProfile {
    private final UUID playerUUID;
    private final Map<JobCategory, Integer> activityCounts;
    private final Map<JobCategory, Double> categoryEarnings;
    private long totalActivitiesCompleted;
    private double totalEarnings;
    
    public PlayerJobProfile(UUID playerUUID) {
        this.playerUUID = playerUUID;
        this.activityCounts = new HashMap<>();
        this.categoryEarnings = new HashMap<>();
        this.totalActivitiesCompleted = 0;
        this.totalEarnings = 0;
    }
    
    /**
     * Record completion of an activity
     */
    public void addActivity(EconomyActivity activity) {
        JobCategory category = activity.getCategory();
        
        // Update counts
        activityCounts.put(category, activityCounts.getOrDefault(category, 0) + 1);
        categoryEarnings.put(category, categoryEarnings.getOrDefault(category, 0.0) + activity.getBaseReward());
        
        // Update totals
        totalActivitiesCompleted++;
        totalEarnings += activity.getBaseReward();
    }
    
    /**
     * Get activities completed in category
     */
    public int getActivityCount(JobCategory category) {
        return activityCounts.getOrDefault(category, 0);
    }
    
    /**
     * Get total earned in category
     */
    public double getCategoryEarnings(JobCategory category) {
        return categoryEarnings.getOrDefault(category, 0.0);
    }
    
    /**
     * Get top earning category
     */
    public JobCategory getTopCategory() {
        return categoryEarnings.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
    }
    
    /**
     * Get job specialization level (based on activity counts)
     */
    public int getSpecializationLevel(JobCategory category) {
        int count = getActivityCount(category);
        if (count < 10) return 0;
        if (count < 25) return 1;
        if (count < 50) return 2;
        if (count < 100) return 3;
        return 4;
    }
    
    /**
     * Get total activities
     */
    public long getTotalActivities() {
        return totalActivitiesCompleted;
    }
    
    /**
     * Get total earnings
     */
    public double getTotalEarnings() {
        return totalEarnings;
    }
    
    /**
     * Get all categories player has worked in
     */
    public Set<JobCategory> getActivatedCategories() {
        return new HashSet<>(activityCounts.keySet());
    }
    
    /**
     * Get efficiency score (earnings per activity)
     */
    public double getEfficiencyScore() {
        if (totalActivitiesCompleted == 0) return 0;
        return totalEarnings / totalActivitiesCompleted;
    }
    
    @Override
    public String toString() {
        JobCategory top = getTopCategory();
        return String.format(
            "§7Activities: §f%d §7| Earnings: §e$%.0f §7| Specialty: §f%s",
            totalActivitiesCompleted,
            totalEarnings,
            top != null ? top.getDisplayName() : "None"
        );
    }
}
