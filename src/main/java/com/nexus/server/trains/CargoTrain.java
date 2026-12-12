package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.network.chat.Component;

/**
 * Cargo train implementation
 * Regular and High-Speed variants for freight transportation
 */
public class CargoTrain extends Train {
    private final TrainClass trainClass;
    private final int cargoSlots;
    private final double maxCapacityWeight;
    private final List<Container> cargoInventories;
    private double currentCargoWeight;
    
    public CargoTrain(TrainClass trainClass, int cargoSlots, double maxSpeed, ServerLevel world) {
        super(TrainType.CARGO, maxSpeed, world);
        this.trainClass = trainClass;
        this.cargoSlots = cargoSlots;
        this.trainType = trainClass == TrainClass.REGULAR ? TrainType.REGULAR_CARGO : TrainType.HIGH_SPEED_CARGO;
        this.cargoInventories = new ArrayList<>();
        
        // Set max weight based on class
        this.maxCapacityWeight = trainClass == TrainClass.REGULAR ? 100000 : 75000;
        this.currentCargoWeight = 0;
        
        // Create cargo cars
        int carsNeeded = (cargoSlots / 5) + 1;
        for (int i = 0; i < carsNeeded; i++) {
            addCar(new TrainCar("Cargo Car " + (i + 1), 2000));
        }
    }
    
    /**
     * Add cargo (inventory) to the train
     */
    public boolean addCargo(Container inventory) {
        if (cargoInventories.size() < cargoSlots) {
            cargoInventories.add(inventory);
            // Estimate weight based on inventory contents
            currentCargoWeight += estimateInventoryWeight(inventory);
            return currentCargoWeight <= maxCapacityWeight;
        }
        return false;
    }
    
    /**
     * Remove cargo from the train
     */
    public void removeCargo(Container inventory) {
        if (cargoInventories.remove(inventory)) {
            currentCargoWeight -= estimateInventoryWeight(inventory);
        }
    }
    
    /**
     * Estimate weight of an inventory
     */
    private double estimateInventoryWeight(Container inventory) {
        double weight = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (!inventory.getItem(i).isEmpty()) {
                weight += inventory.getItem(i).getCount() * 10; // Simple weight calc
            }
        }
        return weight;
    }
    
    /**
     * Get all cargo inventories
     */
    public List<Container> getCargo() {
        return new ArrayList<>(cargoInventories);
    }
    
    /**
     * Get cargo capacity
     */
    public int getCargoSlots() {
        return cargoSlots;
    }
    
    /**
     * Get current cargo count
     */
    public int getCurrentCargoCount() {
        return cargoInventories.size();
    }
    
    /**
     * Get current cargo weight
     */
    public double getCurrentCargoWeight() {
        return currentCargoWeight;
    }
    
    /**
     * Check if train is at capacity
     */
    public boolean isFull() {
        return cargoInventories.size() >= cargoSlots || currentCargoWeight >= maxCapacityWeight;
    }
    
    /**
     * Get cargo capacity percentage
     */
    public double getCapacityPercentage() {
        return Math.min(
            (double) cargoInventories.size() / cargoSlots,
            currentCargoWeight / maxCapacityWeight
        ) * 100;
    }
    
    /**
     * Get train class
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
        return maxCapacityWeight;
    }
    
    @Override
    protected void arriveAtStation(Station station) {
        super.arriveAtStation(station);
        // Station will handle cargo loading/unloading
        // This is where cargo exchange happens
    }
}
