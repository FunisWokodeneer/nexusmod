package com.nexus.server.trains;

import java.util.*;

/**
 * A defined route with multiple stations
 */
public class TrainRoute {
    private final String name;
    private final List<Station> stations;
    private final int priority;
    
    public TrainRoute(String name) {
        this(name, 0);
    }
    
    public TrainRoute(String name, int priority) {
        this.name = name;
        this.stations = new ArrayList<>();
        this.priority = priority;
    }
    
    /**
     * Add a station to the route
     */
    public void addStation(Station station) {
        stations.add(station);
    }
    
    /**
     * Remove a station from the route
     */
    public void removeStation(Station station) {
        stations.remove(station);
    }
    
    /**
     * Get all stations on this route
     */
    public List<Station> getStations() {
        return new ArrayList<>(stations);
    }
    
    /**
     * Get route name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Get route priority (for scheduling)
     */
    public int getPriority() {
        return priority;
    }
    
    /**
     * Get total route distance
     */
    public double getTotalDistance() {
        double distance = 0;
        for (int i = 0; i < stations.size() - 1; i++) {
            distance += stations.get(i).getPosition().distanceTo(
                stations.get(i + 1).getPosition()
            );
        }
        return distance;
    }
    
    /**
     * Get estimated travel time (in minutes)
     */
    public double getEstimatedTravelTime(double speed) {
        return getTotalDistance() / (speed * 20 / 60); // Convert to game ticks
    }
    
    /**
     * Check if route has cycles/loops
     */
    public boolean isLoop() {
        return !stations.isEmpty() && stations.get(0).equals(stations.get(stations.size() - 1));
    }
    
    @Override
    public String toString() {
        return name + " (" + stations.size() + " stations)";
    }
}
