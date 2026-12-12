package com.nexus.server.infrastructure;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;

/**
 * 911 Emergency services system
 */
public class EmergencyServices {
    private static final EmergencyServices INSTANCE = new EmergencyServices();
    private final Queue<EmergencyCall> emergencyCalls;
    private final List<UUID> availableOfficers;
    private final Map<UUID, EmergencyCall> assignedCalls;
    
    private EmergencyServices() {
        this.emergencyCalls = new LinkedList<>();
        this.availableOfficers = new ArrayList<>();
        this.assignedCalls = new HashMap<>();
    }
    
    public static EmergencyServices getInstance() {
        return INSTANCE;
    }
    
    /**
     * File emergency call
     */
    public EmergencyCall call911(ServerPlayer caller, String emergencyType, String description) {
        EmergencyCall call = new EmergencyCall(
            UUID.randomUUID(),
            caller.getUUID(),
            caller.getName().getString(),
            new Vec3(caller.getX(), caller.getY(), caller.getZ()),
            emergencyType,
            description
        );
        emergencyCalls.add(call);
        return call;
    }
    
    /**
     * Register as emergency officer
     */
    public void registerOfficer(UUID playerUUID) {
        if (!availableOfficers.contains(playerUUID)) {
            availableOfficers.add(playerUUID);
        }
    }
    
    /**
     * Unregister as emergency officer
     */
    public void unregisterOfficer(UUID playerUUID) {
        availableOfficers.remove(playerUUID);
        // Drop any assigned calls
        assignedCalls.entrySet().removeIf(e -> e.getKey().equals(playerUUID));
    }
    
    /**
     * Get next available emergency call
     */
    public EmergencyCall getNextCall() {
        while (!emergencyCalls.isEmpty()) {
            EmergencyCall call = emergencyCalls.peek();
            if (!call.isResolved()) {
                return call;
            }
            emergencyCalls.poll();
        }
        return null;
    }
    
    /**
     * Dispatch officer to call
     */
    public boolean dispatchOfficer(UUID officerUUID, EmergencyCall call) {
        if (availableOfficers.contains(officerUUID)) {
            call.setAssignedOfficer(officerUUID);
            assignedCalls.put(officerUUID, call);
            return true;
        }
        return false;
    }
    
    /**
     * Resolve emergency call
     */
    public void resolveCall(UUID callId) {
        for (EmergencyCall call : emergencyCalls) {
            if (call.getCallId().equals(callId)) {
                call.resolve();
                break;
            }
        }
    }
    
    /**
     * Get all pending calls
     */
    public List<EmergencyCall> getPendingCalls() {
        return emergencyCalls.stream()
            .filter(call -> !call.isResolved())
            .toList();
    }
    
    /**
     * Emergency call data
     */
    public static class EmergencyCall {
        private final UUID callId;
        private final UUID callerUUID;
        private final String callerName;
        private final Vec3 location;
        private final String emergencyType;
        private final String description;
        private final long callTime;
        private UUID assignedOfficer;
        private boolean resolved;
        
        public EmergencyCall(UUID callId, UUID caller, String callerName, Vec3 location, 
                            String type, String description) {
            this.callId = callId;
            this.callerUUID = caller;
            this.callerName = callerName;
            this.location = location;
            this.emergencyType = type;
            this.description = description;
            this.callTime = System.currentTimeMillis();
            this.resolved = false;
        }
        
        public UUID getCallId() { return callId; }
        public UUID getCaller() { return callerUUID; }
        public String getCallerName() { return callerName; }
        public Vec3 getLocation() { return location; }
        public String getEmergencyType() { return emergencyType; }
        public String getDescription() { return description; }
        public long getCallTime() { return callTime; }
        public UUID getAssignedOfficer() { return assignedOfficer; }
        public void setAssignedOfficer(UUID officer) { this.assignedOfficer = officer; }
        public boolean isResolved() { return resolved; }
        public void resolve() { this.resolved = true; }
        
        public long getTimeSinceCall() {
            return System.currentTimeMillis() - callTime;
        }
        
        public String getStatusInfo() {
            long elapsed = getTimeSinceCall() / 1000;
            String status = assignedOfficer != null ? "§aAssigned" : "§cPending";
            return String.format(
                "§7Call: %s §7| Type: §f%s §7| Elapsed: §f%ds",
                status,
                emergencyType,
                elapsed
            );
        }
    }
}

/**
 * Emergency types
 */
enum EmergencyType {
    FIRE("Fire", "🔥"),
    MEDICAL("Medical", "🚑"),
    POLICE("Police", "🚔"),
    ACCIDENT("Accident", "⚠️"),
    THEFT("Theft", "🚨"),
    OTHER("Other", "❓");
    
    private final String displayName;
    private final String icon;
    
    EmergencyType(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }
    
    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
}
