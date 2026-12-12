package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/**
 * Passenger train implementation
 * Metro (slow, all stops) and High-Speed (fast, limited stops) variants
 */
public class PassengerTrain extends Train {
    private final TrainClass trainClass;
    private final int maxCapacity;
    private final List<ServerPlayer> passengers;
    private final double ticketPrice;
    
    public PassengerTrain(TrainClass trainClass, int maxCapacity, double maxSpeed, ServerLevel world) {
        super(TrainType.PASSENGER, maxSpeed, world);
        this.trainClass = trainClass;
        this.maxCapacity = maxCapacity;
        this.passengers = new ArrayList<>();
        this.trainType = trainClass == TrainClass.METRO ? TrainType.METRO : TrainType.HIGH_SPEED_PASSENGER;
        
        // Set ticket price based on class
        this.ticketPrice = trainClass == TrainClass.METRO ? 5 : 20;
        
        // Create passenger cars
        for (int i = 0; i < 4; i++) {
            addCar(new TrainCar("Passenger Car " + (i + 1), 1500));
        }
    }
    
    /**
     * Add a passenger to the train
     */
    public void addPassenger(ServerPlayer player) {
        if (passengers.size() < maxCapacity) {
            passengers.add(player);
            player.sendSystemMessage(
                Component.literal("§6Welcome aboard! Ticket cost: §e$" + (int)ticketPrice));
        }
    }
    
    /**
     * Remove a passenger from the train
     */
    public void removePassenger(ServerPlayer player) {
        passengers.remove(player);
        player.sendSystemMessage(Component.literal("§6You have exited the train"));
    }
    
    /**
     * Get current passengers
     */
    public List<ServerPlayer> getPassengers() {
        return new ArrayList<>(passengers);
    }
    
    /**
     * Get max capacity
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }
    
    /**
     * Get ticket price
     */
    public double getTicketPrice() {
        return ticketPrice;
    }
    
    /**
     * Get train class (metro or high-speed)
     */
    public TrainClass getTrainClass() {
        return trainClass;
    }
    
    /**
     * Check if this is express service
     */
    public boolean isExpress() {
        return trainClass == TrainClass.HIGH_SPEED;
    }
    
    @Override
    public double getMaxWeight() {
        return 2000; // Passenger trains relatively light
    }
    
    @Override
    protected void arriveAtStation(Station station) {
        super.arriveAtStation(station);
        
        // Notify passengers of stop
        String stationName = station.getName();
        for (ServerPlayer passenger : passengers) {
            passenger.sendSystemMessage(
                Component.literal("§b⛔ Arriving at: §f" + stationName));
        }
    }
}
