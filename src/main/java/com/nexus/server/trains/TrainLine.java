package com.nexus.server.trains;

import java.util.*;

/**
 * A named train line with a route and schedule
 */
public class TrainLine {
    private final String name;
    private final String color;
    private final TrainRoute route;
    private final TrainType trainType;
    private final long departureInterval; // In server ticks
    private final Queue<Train> activeTrains;
    
    public TrainLine(String name, String color, TrainType trainType, 
                     TrainRoute route, long departureInterval) {
        this.name = name;
        this.color = color;
        this.route = route;
        this.trainType = trainType;
        this.departureInterval = departureInterval;
        this.activeTrains = new LinkedList<>();
    }
    
    /**
     * Get line name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Get line color (for map display)
     */
    public String getColor() {
        return color;
    }
    
    /**
     * Get train type for this line
     */
    public TrainType getTrainType() {
        return trainType;
    }
    
    /**
     * Get route
     */
    public TrainRoute getRoute() {
        return route;
    }
    
    /**
     * Get departure interval (ticks)
     */
    public long getDepartureInterval() {
        return departureInterval;
    }
    
    /**
     * Add a train to this line
     */
    public void addTrain(Train train) {
        train.setRoute(route);
        activeTrains.add(train);
    }
    
    /**
     * Get all active trains on this line
     */
    public Queue<Train> getActiveTrains() {
        return new LinkedList<>(activeTrains);
    }
    
    /**
     * Remove a train from the line
     */
    public void removeTrain(Train train) {
        activeTrains.remove(train);
    }
    
    /**
     * Get estimated travel time for a single trip
     */
    public double getEstimatedTravelTime() {
        double totalDistance = route.getTotalDistance();
        double avgSpeed = 10; // Average speed in m/s (varies by train type)
        return totalDistance / avgSpeed / 60; // Convert to minutes
    }
    
    /**
     * Get display info
     */
    public String getDisplayInfo() {
        return String.format(
            "§b%s Line\n§7Type: §f%s\n§7Route: §f%d stations\n§7Trains: §f%d active",
            name,
            trainType.getDisplayName(),
            route.getStations().size(),
            activeTrains.size()
        );
    }
    
    @Override
    public String toString() {
        return name + " (" + trainType.getDisplayName() + ") - " + route.getStations().size() + " stops";
    }
}
