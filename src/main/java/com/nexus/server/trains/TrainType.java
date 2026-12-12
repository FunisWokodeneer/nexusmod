package com.nexus.server.trains;

/**
 * Enumeration of train types
 */
public enum TrainType {
    METRO("Metro Train"),
    HIGH_SPEED_PASSENGER("High-Speed Passenger Train"),
    REGULAR_CARGO("Cargo Train"),
    HIGH_SPEED_CARGO("High-Speed Cargo Train"),
    GOVERNMENT_SUPPLY("Government Supply Train"),
    PASSENGER("Passenger Train"),
    CARGO("Cargo Train");
    
    private final String displayName;
    
    TrainType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
