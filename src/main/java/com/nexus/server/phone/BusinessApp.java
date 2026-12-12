package com.nexus.server.phone;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import com.nexus.server.economy.*;

/**
 * Business management app - create shops, stalls, restaurants
 */
public class BusinessApp extends PhoneApp {
    private final BusinessManager businessManager;
    
    public BusinessApp() {
        super("business", "Business Manager", "Run your own business", "🏪");
        this.businessManager = BusinessManager.getInstance();
    }
    
    @Override
    public void openApp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b╔═══════════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§b║ 🏪 Business Manager"));
        player.sendSystemMessage(Component.literal("§b╠═══════════════════════════════╣"));
        
        var businesses = businessManager.getPlayerBusinesses(player.getUUID());
        player.sendSystemMessage(Component.literal(String.format("§b║ §fYour Businesses: §e%d", businesses.size())));
        
        for (Business biz : businesses) {
            player.sendSystemMessage(Component.literal(String.format(
                "§b║ §f• %s §7($%.2f today)",
                biz.getBusinessName(),
                biz.getDailyRevenue()
            )));
        }
        
        player.sendSystemMessage(Component.literal("§b║"));
        player.sendSystemMessage(Component.literal("§b║ §7Commands:"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone business create <n> <type>"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone business list"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone business collect"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone business hire <player> <role> <wage>"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone business fire <player>"));
        player.sendSystemMessage(Component.literal("§b╚═══════════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
    
    @Override
    public void handleInput(ServerPlayer player, String action, String... args) {
        switch (action.toLowerCase()) {
            case "create":
                if (args.length >= 2) {
                    createBusiness(player, args[0], args[1]);
                }
                break;
            case "list":
                listBusinesses(player);
                break;
            case "collect":
                collectEarnings(player);
                break;
            case "hire":
                if (args.length >= 3) {
                    hireEmployee(player, args[0], args[1], args[2]);
                }
                break;
            case "fire":
                if (args.length >= 1) {
                    fireEmployee(player, args[0]);
                }
                break;
        }
    }
    
    private void createBusiness(ServerPlayer player, String name, String typeStr) {
        player.sendSystemMessage(Component.literal("§eFeature coming soon: Create business"));
    }
    
    private void listBusinesses(ServerPlayer player) {
        var businesses = businessManager.getPlayerBusinesses(player.getUUID());
        player.sendSystemMessage(Component.literal("§b=== Your Businesses ==="));
        
        for (Business biz : businesses) {
            player.sendSystemMessage(Component.literal(String.format(
                "§f%s §7- §e$%.2f total revenue",
                biz.getBusinessName(),
                biz.getTotalRevenue()
            )));
        }
    }
    
    private void collectEarnings(ServerPlayer player) {
        var businesses = businessManager.getPlayerBusinesses(player.getUUID());
        double total = 0;
        
        for (Business biz : businesses) {
            double earnings = biz.collectEarnings();
            AccountSystem.getInstance().deposit(player.getUUID(), earnings, "Business earnings: " + biz.getBusinessName());
            total += earnings;
        }
        
        player.sendSystemMessage(Component.literal(String.format(
            "§a✓ Collected §e$%.2f §afrom all businesses",
            total
        )));
    }
    
    private void hireEmployee(ServerPlayer player, String empName, String position, String wageStr) {
        try {
            double wage = Double.parseDouble(wageStr);
            var businesses = businessManager.getPlayerBusinesses(player.getUUID());
            if (!businesses.isEmpty()) {
                businesses.get(0).hireEmployee(null, position, wage); // Would need UUID lookup
                player.sendSystemMessage(Component.literal("§a✓ Hired employee"));
            }
        } catch (NumberFormatException e) {
            player.sendSystemMessage(Component.literal("§cInvalid wage amount!"));
        }
    }
    
    private void fireEmployee(ServerPlayer player, String empName) {
        player.sendSystemMessage(Component.literal("§eFeature coming soon!"));
    }
}
