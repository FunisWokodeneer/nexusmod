package com.nexus.server.trains;

import java.util.*;
import net.minecraft.world.Container;

/**
 * Represents a cargo delivery order
 */
public class Delivery {
    private final UUID uuid;
    private final UUID sender;
    private final Station sourceStation;
    private final Station destinationStation;
    private final Container items;
    private final long orderTime;
    private DeliveryStatus status;
    private String deliveryCode; // 4-digit code for pickup
    private long deliveryTime;
    private double cost;
    
    public Delivery(UUID sender, Station source, Station destination, Container items) {
        this.uuid = UUID.randomUUID();
        this.sender = sender;
        this.sourceStation = source;
        this.destinationStation = destination;
        this.items = items;
        this.orderTime = System.currentTimeMillis();
        this.status = DeliveryStatus.PENDING;
        this.deliveryCode = generateCode();
        this.cost = calculateCost();
    }
    
    /**
     * Generate random 4-digit code
     */
    private String generateCode() {
        Random rand = new Random();
        return String.format("%04d", rand.nextInt(10000));
    }
    
    /**
     * Calculate delivery cost
     */
    private double calculateCost() {
        double baseFee = 100;
        double distance = sourceStation.getPosition().distanceTo(destinationStation.getPosition());
        double distanceFee = (distance / 100) * 1; // 1 emerald per 100 blocks
        
        // Weight calculation
        double weightFee = 0;
        for (int i = 0; i < items.getContainerSize(); i++) {
            if (!items.getItem(i).isEmpty()) {
                weightFee += items.getItem(i).getCount() * 0.1;
            }
        }
        
        return baseFee + distanceFee + weightFee;
    }
    
    /**
     * Get delivery UUID
     */
    public UUID getUUID() {
        return uuid;
    }
    
    /**
     * Get sender UUID
     */
    public UUID getSender() {
        return sender;
    }
    
    /**
     * Get source station
     */
    public Station getSourceStation() {
        return sourceStation;
    }
    
    /**
     * Get destination station
     */
    public Station getDestinationStation() {
        return destinationStation;
    }
    
    /**
     * Get items in delivery
     */
    public Container getItems() {
        return items;
    }
    
    /**
     * Get delivery status
     */
    public DeliveryStatus getStatus() {
        return status;
    }
    
    /**
     * Set delivery status
     */
    public void setStatus(DeliveryStatus status) {
        this.status = status;
        if (status == DeliveryStatus.DELIVERED) {
            this.deliveryTime = System.currentTimeMillis();
        }
    }
    
    /**
     * Get pickup code
     */
    public String getDeliveryCode() {
        return deliveryCode;
    }
    
    /**
     * Check if code is correct
     */
    public boolean verifyCode(String code) {
        return deliveryCode.equals(code);
    }
    
    /**
     * Get delivery cost
     */
    public double getCost() {
        return cost;
    }
    
    /**
     * Get time since order
     */
    public long getTimeSinceOrder() {
        return System.currentTimeMillis() - orderTime;
    }
    
    /**
     * Check if delivery has expired (24 hours)
     */
    public boolean isExpired() {
        return getTimeSinceOrder() > 24 * 60 * 60 * 1000;
    }
    
    @Override
    public String toString() {
        return String.format(
            "Delivery #%s: %s -> %s ($%.0f)",
            uuid.toString().substring(0, 8),
            sourceStation.getName(),
            destinationStation.getName(),
            cost
        );
    }
}

/**
 * Delivery status enumeration
 */
enum DeliveryStatus {
    PENDING("Pending"),
    IN_TRANSIT("In Transit"),
    DELIVERED("Delivered"),
    PICKED_UP("Picked Up"),
    EXPIRED("Expired");
    
    private final String displayName;
    
    DeliveryStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
