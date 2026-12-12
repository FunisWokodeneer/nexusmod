package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;

/**
 * Public station - government-operated, accessible to all players
 */
public class PublicStation extends Station {
    private double monthlyCompensation;
    private UUID operatorUUID;
    private Container pickupInventory; // For government supply train pickups
    private long lastPaymentTime;
    
    public PublicStation(String name, double x, double y, double z) {
        super(name, StationType.PUBLIC, x, y, z);
        this.monthlyCompensation = 1000; // Default payment
        this.pickupInventory = new SimpleContainer(27); // 3x9 inventory
        this.lastPaymentTime = System.currentTimeMillis();
    }
    
    /**
     * Set the operator (player/company managing this station)
     */
    public void setOperator(UUID operatorUUID, double compensation) {
        this.operatorUUID = operatorUUID;
        this.monthlyCompensation = compensation;
    }
    
    /**
     * Get operator UUID
     */
    public UUID getOperator() {
        return operatorUUID;
    }
    
    /**
     * Get monthly compensation
     */
    public double getMonthlyCompensation() {
        return monthlyCompensation;
    }
    
    /**
     * Get pickup inventory for supply train
     */
    public Container getPickupInventory() {
        return pickupInventory;
    }
    
    /**
     * Process monthly payment to operator
     */
    public void processMonthlyPayment() {
        if (operatorUUID != null) {
            // Integration with economy system would happen here
            lastPaymentTime = System.currentTimeMillis();
        }
    }
    
    @Override
    public boolean canAccess(ServerPlayer player) {
        return true; // Public stations are accessible to all
    }
    
    @Override
    public String getDisplayInfo() {
        return String.format(
            "§b%s (Public Station)\n§7Operator: §f%s\n§7Monthly Pay: §e$%.0f",
            name,
            operatorUUID != null ? operatorUUID.toString().substring(0, 8) : "Unassigned",
            monthlyCompensation
        );
    }
    
    @Override
    public String toString() {
        return name + " (PUBLIC) - $" + (int)monthlyCompensation + "/mo";
    }
}
