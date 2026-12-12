package com.nexus.server.trains;

import net.minecraft.world.phys.Vec3;

/**
 * Individual train car / wagon
 * Part of a train consist
 */
public class TrainCar {
    private final String name;
    private final double weight;
    private Vec3 position;
    private double yaw;
    
    public TrainCar(String name, double weight) {
        this.name = name;
        this.weight = weight;
        this.position = Vec3.ZERO;
        this.yaw = 0;
    }
    
    /**
     * Get car name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Get car weight (empty)
     */
    public double getWeight() {
        return weight;
    }
    
    /**
     * Set car position
     */
    public void setPosition(double x, double y, double z) {
        this.position = new Vec3(x, y, z);
    }
    
    /**
     * Get car position
     */
    public Vec3 getPosition() {
        return position;
    }
    
    /**
     * Set car rotation
     */
    public void setYaw(double yaw) {
        this.yaw = yaw;
    }
    
    /**
     * Get car rotation
     */
    public double getYaw() {
        return yaw;
    }
    
    @Override
    public String toString() {
        return name + " [" + weight + "kg]";
    }
}
