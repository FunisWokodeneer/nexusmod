package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Central manager for the Nexus Train System
 * Handles train spawning, scheduling, routing, and coordination
 */
public class TrainSystem {
    private static final TrainSystem INSTANCE = new TrainSystem();
    private final Map<UUID, Train> activeTroys = new HashMap<>();
    private final Map<String, TrainLine> trainLines = new HashMap<>();
    private final TrainScheduler scheduler;
    
    private TrainSystem() {
        this.scheduler = new TrainScheduler();
    }
    
    public static TrainSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * Create a new train of a specific type
     */
    public Train createTrain(TrainType type, ServerLevel world, double x, double y, double z) {
        Train train;
        
        switch (type) {
            case METRO:
                train = new PassengerTrain(TrainClass.METRO, 32, 10.0, world);
                break;
            case HIGH_SPEED_PASSENGER:
                train = new PassengerTrain(TrainClass.HIGH_SPEED, 24, 25.0, world);
                break;
            case REGULAR_CARGO:
                train = new CargoTrain(TrainClass.REGULAR, 15, 8.0, world);
                break;
            case HIGH_SPEED_CARGO:
                train = new CargoTrain(TrainClass.HIGH_SPEED, 10, 18.0, world);
                break;
            case GOVERNMENT_SUPPLY:
                train = new GovernmentSupplyTrain(world);
                break;
            default:
                return null;
        }
        
        train.setPosition(x, y, z);
        activeTroys.put(train.getUUID(), train);
        return train;
    }
    
    /**
     * Register a train line with schedule and stations
     */
    public void registerTrainLine(String name, TrainLine line) {
        trainLines.put(name.toLowerCase(), line);
        scheduler.scheduleTrainLine(line);
    }
    
    /**
     * Get all active trains
     */
    public Collection<Train> getActiveTroys() {
        return new ArrayList<>(activeTroys.values());
    }
    
    /**
     * Get train by UUID
     */
    public Train getTrain(UUID uuid) {
        return activeTroys.get(uuid);
    }
    
    /**
     * Remove a train from the system
     */
    public void removeTrain(UUID uuid) {
        activeTroys.remove(uuid);
    }
    
    /**
     * Tick all trains and update their positions
     */
    public void tick(ServerLevel world) {
        for (Train train : activeTroys.values()) {
            train.tick(world);
        }
        scheduler.tick();
    }
    
    /**
     * Board a player on a train
     */
    public boolean boardTrain(ServerPlayer player, Train train) {
        if (train instanceof PassengerTrain) {
            PassengerTrain pTrain = (PassengerTrain) train;
            if (pTrain.getPassengers().size() < pTrain.getMaxCapacity()) {
                pTrain.addPassenger(player);
                player.sendSystemMessage(
                    Component.literal("§6Boarded " + train.getTrainType().getDisplayName()));
                return true;
            } else {
                player.sendSystemMessage(Component.literal("§cTrain is full!"));
                return false;
            }
        }
        return false;
    }
    
    /**
     * Get train line by name
     */
    public TrainLine getTrainLine(String name) {
        return trainLines.get(name.toLowerCase());
    }
    
    /**
     * Get all train lines
     */
    public Collection<TrainLine> getAllTrainLines() {
        return new ArrayList<>(trainLines.values());
    }
}
