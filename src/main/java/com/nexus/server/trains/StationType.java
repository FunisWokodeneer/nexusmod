package com.nexus.server.trains;

/**
 * Station type enumeration
 */
public enum StationType {
    PUBLIC("Public"),
    PRIVATE("Private"),
    GOVERNMENT("Government");
    
    private final String displayName;
    
    StationType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
