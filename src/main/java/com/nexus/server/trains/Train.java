package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;

/**
 * Base class for all train types
 * Handles movement, physics, and train car management
 */
public abstract class Train {
    protected UUID uuid;
    protected TrainType trainType;
    protected Vec3 position;
    protected Vec3 velocity;
    protected double maxSpeed;
    protected double currentSpeed;
    protected List<TrainCar> cars;
    protected TrainRoute currentRoute;
    protected int stationIndex;
    protected boolean isMoving;
    protected double weight;
    protected ServerLevel world;
    
    public Train(TrainType type, double maxSpeed, ServerLevel world) {
        this.uuid = UUID.randomUUID();
        this.trainType = type;
        this.maxSpeed = maxSpeed;
        this.currentSpeed = 0;
        this.cars = new ArrayList<>();
        this.stationIndex = 0;
        this.isMoving = false;
        this.weight = 0;
        this.world = world;
        this.velocity = Vec3.ZERO;
        this.position = Vec3.ZERO;
    }
    
    /**
     * Set the train's position in world
     */
    public void setPosition(double x, double y, double z) {
        this.position = new Vec3(x, y, z);
        updateCarPositions();
    }
    
    /**
     * Update all train cars' positions based on train position
     */
    protected void updateCarPositions() {
        for (int i = 0; i < cars.size(); i++) {
            double offset = i * 2.0; // 2 blocks between cars
            cars.get(i).setPosition(
                position.x - offset * Math.cos(getYaw()),
                position.y,
                position.z - offset * Math.sin(getYaw())
            );
        }
    }
    
    /**
     * Main tick - update train physics and movement
     */
    public void tick(ServerLevel world) {
        if (currentRoute == null) return;
        
        // Simple movement: accelerate up to max speed, decelerate at stations
        if (isMoving) {
            if (currentSpeed < maxSpeed) {
                currentSpeed += 0.5; // acceleration
            }
        } else {
            if (currentSpeed > 0) {
                currentSpeed -= 1.0; // deceleration
            }
        }
        
        // Calculate weight penalty on speed
        double weightFactor = 1.0 - (weight / getMaxWeight()) * 0.3; // 30% penalty when full
        double actualSpeed = currentSpeed * weightFactor;
        
        // Move train forward
        Vec3 direction = getRouteDirection();
        if (direction != null) {
            position = position.add(direction.normalize().scale(actualSpeed / 20.0));
            updateCarPositions();
        }
        
        // Check if at station
        checkStationProximity();
    }
    
    /**
     * Get direction toward next station on route
     */
    private Vec3 getRouteDirection() {
        if (currentRoute == null || stationIndex >= currentRoute.getStations().size()) {
            return null;
        }
        
        Station nextStation = currentRoute.getStations().get(stationIndex);
        Vec3 nextPos = nextStation.getPosition();
        return nextPos.subtract(position).normalize();
    }
    
    /**
     * Check if train is near a station
     */
    private void checkStationProximity() {
        if (currentRoute == null || stationIndex >= currentRoute.getStations().size()) {
            return;
        }
        
        Station nextStation = currentRoute.getStations().get(stationIndex);
        double distance = position.distanceTo(nextStation.getPosition());
        
        if (distance < 2.0) {
            arriveAtStation(nextStation);
            stationIndex++;
            if (stationIndex >= currentRoute.getStations().size()) {
                // Route complete - loop or stop
                completeRoute();
            }
        }
    }
    
    /**
     * Handle arrival at station
     */
    protected void arriveAtStation(Station station) {
        isMoving = false;
        currentSpeed = 0;
        // Cargo loading/unloading would happen here
    }
    
    /**
     * Handle route completion
     */
    protected void completeRoute() {
        stationIndex = 0;
        isMoving = false;
        currentSpeed = 0;
    }
    
    /**
     * Set the route for this train
     */
    public void setRoute(TrainRoute route) {
        this.currentRoute = route;
        this.stationIndex = 0;
        this.isMoving = true;
    }
    
    /**
     * Add a train car to this train
     */
    public void addCar(TrainCar car) {
        cars.add(car);
        weight += car.getWeight();
    }
    
    /**
     * Get all train cars
     */
    public List<TrainCar> getCars() {
        return new ArrayList<>(cars);
    }
    
    /**
     * Get train UUID
     */
    public UUID getUUID() {
        return uuid;
    }
    
    /**
     * Get train type
     */
    public TrainType getTrainType() {
        return trainType;
    }
    
    /**
     * Get current position
     */
    public Vec3 getPosition() {
        return position;
    }
    
    /**
     * Get current speed
     */
    public double getCurrentSpeed() {
        return currentSpeed;
    }
    
    /**
     * Get max speed
     */
    public double getMaxSpeed() {
        return maxSpeed;
    }
    
    /**
     * Get current weight
     */
    public double getWeight() {
        return weight;
    }
    
    /**
     * Get max weight capacity
     */
    public abstract double getMaxWeight();
    
    /**
     * Get train yaw (rotation)
     */
    protected double getYaw() {
        return Math.atan2(velocity.z, velocity.x);
    }
    
    /**
     * Check if train is currently moving
     */
    public boolean isMoving() {
        return isMoving;
    }
    
    /**
     * Emergency stop
     */
    public void emergencyStop() {
        isMoving = false;
        currentSpeed = 0;
    }
    
    /**
     * Save train state to NBT
     */
    public CompoundTag toNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putString("uuid", uuid.toString());
        tag.putString("type", trainType.name());
        tag.putDouble("x", position.x);
        tag.putDouble("y", position.y);
        tag.putDouble("z", position.z);
        tag.putDouble("speed", currentSpeed);
        tag.putBoolean("moving", isMoving);
        return tag;
    }
}
