package com.nexus.server.infrastructure;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;

/**
 * Custom sign system for businesses, streets, etc.
 */
public class SignSystem {
    private static final SignSystem INSTANCE = new SignSystem();
    private final Map<BlockPos, CustomSign> signs;
    
    private SignSystem() {
        this.signs = new HashMap<>();
    }
    
    public static SignSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * Create a sign at location
     */
    public void createSign(BlockPos pos, String[] lines, SignType type) {
        CustomSign sign = new CustomSign(pos, lines, type);
        signs.put(pos, sign);
    }
    
    /**
     * Get sign at location
     */
    public CustomSign getSign(BlockPos pos) {
        return signs.get(pos);
    }
    
    /**
     * Update sign text
     */
    public void updateSign(BlockPos pos, String[] newLines) {
        CustomSign sign = signs.get(pos);
        if (sign != null) {
            sign.setLines(newLines);
        }
    }
    
    /**
     * Delete sign
     */
    public void deleteSign(BlockPos pos) {
        signs.remove(pos);
    }
    
    /**
     * Get all signs in radius
     */
    public List<CustomSign> getSignsInRadius(BlockPos center, int radius) {
        List<CustomSign> result = new ArrayList<>();
        for (Map.Entry<BlockPos, CustomSign> entry : signs.entrySet()) {
            if (entry.getKey().distManhattan(center) <= radius) {
                result.add(entry.getValue());
            }
        }
        return result;
    }
    
    /**
     * Custom sign data
     */
    public static class CustomSign {
        private final BlockPos position;
        private String[] lines;
        private final SignType type;
        private long createdTime;
        private UUID creatorUUID;
        
        public CustomSign(BlockPos position, String[] lines, SignType type) {
            this.position = position;
            this.lines = lines;
            this.type = type;
            this.createdTime = System.currentTimeMillis();
        }
        
        public BlockPos getPosition() { return position; }
        public String[] getLines() { return lines; }
        public void setLines(String[] newLines) { this.lines = newLines; }
        public SignType getType() { return type; }
        public UUID getCreator() { return creatorUUID; }
        public void setCreator(UUID uuid) { this.creatorUUID = uuid; }
        
        public String getDisplayText() {
            return String.join("\n", lines);
        }
    }
}

/**
 * Sign types
 */
enum SignType {
    BUSINESS("Business Sign", "§6"),
    STREET("Street Sign", "§b"),
    DIRECTORY("Directory", "§e"),
    WARNING("Warning", "§c"),
    INFORMATION("Information", "§7"),
    SHOP("Shop", "§a");
    
    private final String displayName;
    private final String colorCode;
    
    SignType(String displayName, String colorCode) {
        this.displayName = displayName;
        this.colorCode = colorCode;
    }
    
    public String getDisplayName() { return displayName; }
    public String getColorCode() { return colorCode; }
}
