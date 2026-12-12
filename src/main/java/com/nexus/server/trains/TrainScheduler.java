package com.nexus.server.trains;

import java.util.*;

/**
 * Manages train scheduling and timetables
 */
public class TrainScheduler {
    private final Map<String, TrainLine> trainLines;
    private long serverTick;
    
    public TrainScheduler() {
        this.trainLines = new HashMap<>();
        this.serverTick = 0;
    }
    
    /**
     * Schedule a train line
     */
    public void scheduleTrainLine(TrainLine line) {
        trainLines.put(line.getName().toLowerCase(), line);
    }
    
    /**
     * Get a train line by name
     */
    public TrainLine getTrainLine(String name) {
        return trainLines.get(name.toLowerCase());
    }
    
    /**
     * Update scheduler (called each server tick)
     */
    public void tick() {
        serverTick++;
        
        // Check if any trains should depart
        for (TrainLine line : trainLines.values()) {
            if (shouldTrainDepart(line, serverTick)) {
                // Train departure logic would be handled by the line
            }
        }
    }
    
    /**
     * Determine if a train should depart based on schedule
     */
    private boolean shouldTrainDepart(TrainLine line, long tick) {
        long departureInterval = line.getDepartureInterval();
        return tick % departureInterval == 0;
    }
    
    /**
     * Get all scheduled train lines
     */
    public Collection<TrainLine> getAllTrainLines() {
        return new ArrayList<>(trainLines.values());
    }
}
