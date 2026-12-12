package com.nexus.server.trains;

/**
 * Train service class (metro/high-speed for passengers, regular/high-speed for cargo)
 */
public enum TrainClass {
    METRO("Metro", "Local transit with all stops"),
    HIGH_SPEED("High-Speed", "Express service with limited stops"),
    REGULAR("Regular", "Standard cargo transport"),
    EXPRESS("Express", "Premium express cargo service");
    
    private final String name;
    private final String description;
    
    TrainClass(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
}
