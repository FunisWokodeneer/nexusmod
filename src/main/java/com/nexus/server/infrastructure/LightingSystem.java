package com.nexus.server.infrastructure;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Street lighting and infrastructure system
 */
public class LightingSystem {
    private static final LightingSystem INSTANCE = new LightingSystem();
    private final Map<BlockPos, LightSource> lights;
    
    private LightingSystem() {
        this.lights = new HashMap<>();
    }
    
    public static LightingSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * Create a light source
     */
    public void createLight(BlockPos pos, int brightness, LightType type) {
        LightSource light = new LightSource(pos, brightness, type);
        lights.put(pos, light);
    }
    
    /**
     * Get light at position
     */
    public LightSource getLight(BlockPos pos) {
        return lights.get(pos);
    }
    
    /**
     * Delete light
     */
    public void deleteLight(BlockPos pos) {
        lights.remove(pos);
    }
    
    /**
     * Get all lights in area
     */
    public List<LightSource> getLightsInRadius(BlockPos center, int radius) {
        List<LightSource> result = new ArrayList<>();
        for (LightSource light : lights.values()) {
            if (light.getPosition().distManhattan(center) <= radius) {
                result.add(light);
            }
        }
        return result;
    }
    
    /**
     * Light source data
     */
    public static class LightSource {
        private final BlockPos position;
        private int brightness; // 0-15
        private final LightType type;
        private boolean active;
        
        public LightSource(BlockPos position, int brightness, LightType type) {
            this.position = position;
            this.brightness = Math.max(0, Math.min(15, brightness));
            this.type = type;
            this.active = true;
        }
        
        public BlockPos getPosition() { return position; }
        public int getBrightness() { return brightness; }
        public void setBrightness(int brightness) { 
            this.brightness = Math.max(0, Math.min(15, brightness)); 
        }
        public LightType getType() { return type; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }
}

/**
 * Light types
 */
enum LightType {
    STREET_LAMP("Street Lamp", 12),
    SPOTLIGHT("Spotlight", 15),
    LANTERN("Lantern", 10),
    DECORATIVE("Decorative", 8),
    EMERGENCY("Emergency", 14);
    
    private final String displayName;
    private final int defaultBrightness;
    
    LightType(String displayName, int brightness) {
        this.displayName = displayName;
        this.defaultBrightness = brightness;
    }
    
    public String getDisplayName() { return displayName; }
    public int getDefaultBrightness() { return defaultBrightness; }
}
