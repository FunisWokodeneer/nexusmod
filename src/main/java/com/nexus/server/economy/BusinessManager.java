package com.nexus.server.economy;

import java.util.*;

/**
 * Central manager for all player businesses
 */
public class BusinessManager {
    private static final BusinessManager INSTANCE = new BusinessManager();
    private final Map<UUID, Business> allBusinesses;
    private final Map<UUID, List<UUID>> playerBusinesses;
    
    private BusinessManager() {
        this.allBusinesses = new HashMap<>();
        this.playerBusinesses = new HashMap<>();
    }
    
    public static BusinessManager getInstance() {
        return INSTANCE;
    }
    
    /**
     * Register a new business
     */
    public void registerBusiness(Business business) {
        allBusinesses.put(business.getBusinessId(), business);
        playerBusinesses.computeIfAbsent(business.getOwner(), uuid -> new ArrayList<>())
            .add(business.getBusinessId());
    }
    
    /**
     * Get all player businesses
     */
    public List<Business> getPlayerBusinesses(UUID playerUUID) {
        List<Business> result = new ArrayList<>();
        List<UUID> businessIds = playerBusinesses.getOrDefault(playerUUID, new ArrayList<>());
        for (UUID id : businessIds) {
            Business biz = allBusinesses.get(id);
            if (biz != null) {
                result.add(biz);
            }
        }
        return result;
    }
    
    /**
     * Get business by ID
     */
    public Business getBusiness(UUID businessId) {
        return allBusinesses.get(businessId);
    }
    
    /**
     * Get all businesses
     */
    public Collection<Business> getAllBusinesses() {
        return new ArrayList<>(allBusinesses.values());
    }
    
    /**
     * Process daily business tick
     */
    public void processDailyTick() {
        // Collect earnings from all businesses
        for (Business business : allBusinesses.values()) {
            double earnings = business.collectEarnings();
            if (earnings > 0) {
                AccountSystem.getInstance().deposit(
                    business.getOwner(),
                    earnings,
                    "Business daily earnings: " + business.getBusinessName()
                );
            }
        }
    }
    
    /**
     * Get top businesses by revenue
     */
    public List<Business> getTopBusinesses(int count) {
        return allBusinesses.values().stream()
            .sorted((a, b) -> Double.compare(b.getTotalRevenue(), a.getTotalRevenue()))
            .limit(count)
            .toList();
    }
}
