package com.nexus.server.trains;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;

/**
 * Train derailment mechanics
 */
public class DerailmentSystem {
    
    /**
     * Check if train should derail based on conditions
     */
    public static boolean checkDerailment(Train train, TrainTrack track, ServerLevel world) {
        // Conditions that cause derailment:
        // 1. Too much speed for a sharp turn
        // 2. Weak/degraded track
        // 3. Overweight cargo
        // 4. Emergency stop attempt
        
        double derailmentRisk = calculateDerailmentRisk(train, track);
        
        // Random chance based on risk
        Random rand = new Random();
        return rand.nextDouble() < derailmentRisk;
    }
    
    /**
     * Calculate derailment risk (0.0 to 1.0)
     */
    private static double calculateDerailmentRisk(Train train, TrainTrack track) {
        double risk = 0.01; // Base 1% risk
        
        // Track condition penalty
        double trackCondition = track.getCondition();
        if (trackCondition < 50) {
            risk += (100 - trackCondition) * 0.005; // Up to 2.5% from poor track
        }
        
        // Overspeed risk
        double speedRatio = train.getCurrentSpeed() / train.getMaxSpeed();
        if (speedRatio > 0.9) {
            risk += (speedRatio - 0.9) * 10; // High speed = high risk
        }
        
        // Overweight risk
        if (train instanceof CargoTrain) {
            CargoTrain cargo = (CargoTrain) train;
            double weightRatio = cargo.getWeight() / cargo.getMaxWeight();
            if (weightRatio > 0.95) {
                risk += (weightRatio - 0.95) * 20; // Overloaded = high risk
            }
        }
        
        return Math.min(1.0, risk); // Cap at 100%
    }
    
    /**
     * Handle derailment event
     */
    public static void derailTrain(Train train, TrainTrack track, ServerLevel world) {
        // Stop the train
        train.emergencyStop();
        
        // Damage track
        track.degrade(25); // 25% condition loss
        
        // Drop cargo (if any)
        if (train instanceof CargoTrain) {
            CargoTrain cargo = (CargoTrain) train;
            // Items would be scattered around derailment location
        }
        
        // Damage train (would need rendering system to show damage)
        // For now, just log it
    }
    
    /**
     * Get risk description
     */
    public static String getRiskDescription(Train train, TrainTrack track) {
        double risk = calculateDerailmentRisk(train, track);
        
        if (risk < 0.05) {
            return "§aLow Risk";
        } else if (risk < 0.15) {
            return "§eModerate Risk";
        } else if (risk < 0.30) {
            return "§cHigh Risk";
        } else {
            return "§4CRITICAL Risk - DO NOT PROCEED";
        }
    }
    
    /**
     * Get risk factors
     */
    public static String[] getRiskFactors(Train train, TrainTrack track) {
        List<String> factors = new ArrayList<>();
        
        if (track.getCondition() < 50) {
            factors.add("§7• Poor track condition (" + (int)track.getCondition() + "%)");
        }
        
        double speedRatio = train.getCurrentSpeed() / train.getMaxSpeed();
        if (speedRatio > 0.85) {
            factors.add("§7• High speed (" + (int)(speedRatio * 100) + "%)");
        }
        
        if (train instanceof CargoTrain) {
            CargoTrain cargo = (CargoTrain) train;
            double weightRatio = cargo.getWeight() / cargo.getMaxWeight();
            if (weightRatio > 0.80) {
                factors.add("§7• Heavy load (" + (int)(weightRatio * 100) + "%)");
            }
        }
        
        if (factors.isEmpty()) {
            factors.add("§aNo significant risk factors");
        }
        
        return factors.toArray(new String[0]);
    }
    
    /**
     * Repair derailed train
     */
    public static void repairTrain(Train train, int repairKits) {
        // Each repair kit fixes a portion
        // Would need actual damage tracking on train
    }
}
