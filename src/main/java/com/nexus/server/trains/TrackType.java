package com.nexus.server.trains;

/**
 * Different track types with varying characteristics
 */
public enum TrackType {
    METRO("Metro Track", 0.05, 10, true, false),           // Copper/iron, slow, all trains
    STANDARD_CARGO("Standard Cargo Track", 0.10, 15, false, false), // Iron rails, cargo
    HIGH_SPEED("High-Speed Track", 0.02, 25, false, true), // Iron/diamond, fast, limited trains
    GOVERNMENT("Government Track", 0.03, 10, false, false); // Gold/iron, government only
    
    private final String displayName;
    private final double friction; // 0.0-1.0
    private final double maxGrade; // Max slope in degrees
    private final boolean allowAllTrains;
    private final boolean preferredForHighSpeed;
    
    TrackType(String displayName, double friction, double maxGrade, 
              boolean allowAllTrains, boolean preferredForHighSpeed) {
        this.displayName = displayName;
        this.friction = friction;
        this.maxGrade = maxGrade;
        this.allowAllTrains = allowAllTrains;
        this.preferredForHighSpeed = preferredForHighSpeed;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public double getFriction() {
        return friction;
    }
    
    public double getMaxGrade() {
        return maxGrade;
    }
    
    public boolean allowsAllTrains() {
        return allowAllTrains;
    }
    
    public boolean isPreferredForHighSpeed() {
        return preferredForHighSpeed;
    }
}
