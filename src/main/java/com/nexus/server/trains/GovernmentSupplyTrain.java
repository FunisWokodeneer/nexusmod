package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;

/**
 * Government Supply Train - automated delivery system
 * Runs scheduled routes delivering player orders and collecting payments
 */
public class GovernmentSupplyTrain extends Train {
    private final List<Delivery> pendingDeliveries;
    private final List<Container> collectibles;
    private long lastRunTime;
    private static final long SCHEDULE_INTERVAL = 15 * 60 * 20; // 15 minutes in ticks
    
    public GovernmentSupplyTrain(ServerLevel world) {
        super(TrainType.GOVERNMENT_SUPPLY, 10.0, world);
        this.pendingDeliveries = new ArrayList<>();
        this.collectibles = new ArrayList<>();
        this.lastRunTime = 0;
        
        // Create government cargo cars
        for (int i = 0; i < 5; i++) {
            addCar(new TrainCar("Government Cargo Car " + (i + 1), 2500));
        }
    }
    
    /**
     * Schedule a delivery
     */
    public void scheduleDelivery(Delivery delivery) {
        pendingDeliveries.add(delivery);
    }
    
    /**
     * Get pending deliveries
     */
    public List<Delivery> getPendingDeliveries() {
        return new ArrayList<>(pendingDeliveries);
    }
    
    /**
     * Complete a delivery at a station
     */
    public void completeDelivery(Delivery delivery, Station station) {
        if (pendingDeliveries.remove(delivery)) {
            // Place items in code-locked chest at station
            station.placeDeliveryChest(delivery);
        }
    }
    
    /**
     * Add items to collect from a station
     */
    public void collectFrom(Container inventory) {
        collectibles.add(inventory);
    }
    
    /**
     * Check if train should run based on schedule
     */
    public boolean shouldRun(long currentTime) {
        return currentTime - lastRunTime >= SCHEDULE_INTERVAL || lastRunTime == 0;
    }
    
    /**
     * Mark train as having completed a run
     */
    public void completeRun(long currentTime) {
        lastRunTime = currentTime;
        pendingDeliveries.clear();
        collectibles.clear();
    }
    
    /**
     * Get next scheduled departure time
     */
    public long getNextDeparture(long currentTime) {
        return lastRunTime + SCHEDULE_INTERVAL;
    }
    
    /**
     * Get items pending collection
     */
    public List<Container> getCollectibles() {
        return new ArrayList<>(collectibles);
    }
    
    /**
     * Check if train has deliveries pending
     */
    public boolean hasDeliveries() {
        return !pendingDeliveries.isEmpty();
    }
    
    /**
     * Get delivery status info
     */
    public String getStatusInfo() {
        return String.format(
            "§6Government Supply Train: §f%d deliveries, %d pickups",
            pendingDeliveries.size(),
            collectibles.size()
        );
    }
    
    @Override
    public double getMaxWeight() {
        return 150000; // Government trains can carry more
    }
    
    @Override
    protected void arriveAtStation(Station station) {
        super.arriveAtStation(station);
        
        // Auto-unload deliveries for this station
        List<Delivery> stationDeliveries = new ArrayList<>();
        for (Delivery delivery : new ArrayList<>(pendingDeliveries)) {
            if (delivery.getDestinationStation().equals(station)) {
                completeDelivery(delivery, station);
                stationDeliveries.add(delivery);
            }
        }
        
        // Collect pickups from this station if available
        if (station instanceof PublicStation) {
            PublicStation pubStation = (PublicStation) station;
            Container pickupInventory = pubStation.getPickupInventory();
            if (pickupInventory != null) {
                collectFrom(pickupInventory);
            }
        }
    }
}
