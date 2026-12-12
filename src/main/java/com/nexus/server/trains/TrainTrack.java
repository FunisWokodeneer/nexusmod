package com.nexus.server.trains;

import java.util.*;
import net.minecraft.world.phys.Vec3;

/**
 * A track segment connecting stations
 */
public class TrainTrack {
    private final UUID uuid;
    private final Station stationA;
    private final Station stationB;
    private final TrackType trackType;
    private final List<Vec3> pathPoints;
    private double condition; // 0-100, affects speed
    private UUID ownerUUID;
    
    public TrainTrack(Station stationA, Station stationB, TrackType trackType) {
        this.uuid = UUID.randomUUID();
        this.stationA = stationA;
        this.stationB = stationB;
        this.trackType = trackType;
        this.pathPoints = new ArrayList<>();
        this.condition = 100; // Perfect condition
        
        // Generate path from stationA to stationB
        generatePath();
        
        // Connect stations to track
        stationA.connectTrack(this);
        stationB.connectTrack(this);
    }
    
    /**
     * Generate intermediate path points between stations
     */
    private void generatePath() {
        Vec3 posA = stationA.getPosition();
        Vec3 posB = stationB.getPosition();
        
        int segmentCount = (int) (posA.distanceTo(posB) / 2.0); // 2 blocks per segment
        
        for (int i = 0; i <= segmentCount; i++) {
            double progress = (double) i / segmentCount;
            Vec3 point = posA.lerp(posB, progress);
            pathPoints.add(point);
        }
    }
    
    /**
     * Get track UUID
     */
    public UUID getUUID() {
        return uuid;
    }
    
    /**
     * Get station A
     */
    public Station getStationA() {
        return stationA;
    }
    
    /**
     * Get station B
     */
    public Station getStationB() {
        return stationB;
    }
    
    /**
     * Get track type
     */
    public TrackType getTrackType() {
        return trackType;
    }
    
    /**
     * Get all path points
     */
    public List<Vec3> getPathPoints() {
        return new ArrayList<>(pathPoints);
    }
    
    /**
     * Get track length
     */
    public double getLength() {
        double length = 0;
        for (int i = 0; i < pathPoints.size() - 1; i++) {
            length += pathPoints.get(i).distanceTo(pathPoints.get(i + 1));
        }
        return length;
    }
    
    /**
     * Get track condition (0-100)
     */
    public double getCondition() {
        return condition;
    }
    
    /**
     * Degrade track condition (from use)
     */
    public void degrade(double amount) {
        condition = Math.max(0, condition - amount);
    }
    
    /**
     * Repair track
     */
    public void repair(double amount) {
        condition = Math.min(100, condition + amount);
    }
    
    /**
     * Get speed multiplier based on condition
     */
    public double getSpeedMultiplier() {
        return condition / 100.0 * (1.0 - trackType.getFriction());
    }
    
    /**
     * Set track owner
     */
    public void setOwner(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }
    
    /**
     * Get track owner
     */
    public UUID getOwner() {
        return ownerUUID;
    }
    
    @Override
    public String toString() {
        return stationA.getName() + " <-> " + stationB.getName() + 
               " (" + trackType.name() + ", " + (int)condition + "% condition)";
    }
}
