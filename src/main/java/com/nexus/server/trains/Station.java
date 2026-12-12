package com.nexus.server.trains;

import java.util.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;

/**
 * Base class for train stations
 */
public abstract class Station {
    protected UUID uuid;
    protected String name;
    protected Vec3 position;
    protected StationType type;
    protected List<TrainTrack> connectedTracks;
    protected List<Delivery> stationDeliveries;
    
    public Station(String name, StationType type, double x, double y, double z) {
        this.uuid = UUID.randomUUID();
        this.name = name;
        this.type = type;
        this.position = new Vec3(x, y, z);
        this.connectedTracks = new ArrayList<>();
        this.stationDeliveries = new ArrayList<>();
    }
    
    /**
     * Get station UUID
     */
    public UUID getUUID() {
        return uuid;
    }
    
    /**
     * Get station name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Set station name
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get station position
     */
    public Vec3 getPosition() {
        return position;
    }
    
    /**
     * Get station type
     */
    public StationType getType() {
        return type;
    }
    
    /**
     * Connect a track to this station
     */
    public void connectTrack(TrainTrack track) {
        if (connectedTracks.size() < 4) { // Max 4 track connections per station
            connectedTracks.add(track);
        }
    }
    
    /**
     * Get connected tracks
     */
    public List<TrainTrack> getConnectedTracks() {
        return new ArrayList<>(connectedTracks);
    }
    
    /**
     * Check if player can access this station
     */
    public abstract boolean canAccess(ServerPlayer player);
    
    /**
     * Get station display info
     */
    public abstract String getDisplayInfo();
    
    /**
     * Place a delivery chest for order pickup
     */
    public void placeDeliveryChest(Delivery delivery) {
        stationDeliveries.add(delivery);
    }
    
    /**
     * Get pending deliveries at this station
     */
    public List<Delivery> getDeliveries() {
        return new ArrayList<>(stationDeliveries);
    }
    
    /**
     * Remove a delivery (after pickup)
     */
    public void removeDelivery(Delivery delivery) {
        stationDeliveries.remove(delivery);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Station)) return false;
        Station other = (Station) obj;
        return uuid.equals(other.uuid);
    }
    
    @Override
    public String toString() {
        return name + " (" + type.name() + ")";
    }
}
