package com.nexus.server.economy;

/**
 * Base job class defining earning potential and requirements
 */
public abstract class Job {
    protected String name;
    protected String description;
    protected double basePayRate; // Emeralds per activity
    protected int experiencePerAction;
    protected JobCategory category;
    
    public Job(String name, String description, double basePayRate, int xpPerAction, JobCategory category) {
        this.name = name;
        this.description = description;
        this.basePayRate = basePayRate;
        this.experiencePerAction = xpPerAction;
        this.category = category;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public double getBasePayRate() {
        return basePayRate;
    }
    
    public int getExperiencePerAction() {
        return experiencePerAction;
    }
    
    public JobCategory getCategory() {
        return category;
    }
    
    /**
     * Calculate total pay based on performance multiplier
     */
    public double calculatePay(double performanceMultiplier) {
        return basePayRate * performanceMultiplier;
    }
    
    @Override
    public String toString() {
        return name + " (" + category.getDisplayName() + ") - " + basePayRate + " emeralds";
    }
}
