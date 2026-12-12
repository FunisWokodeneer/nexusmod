package com.nexus.server.commands;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import com.nexus.server.economy.*;
import com.nexus.server.util.NexusUtils;

/**
 * Economy system commands
 * Usage: /economy <subcommand> [args]
 */
public class EconomyCommands {
    private static final EconomySystem economy = EconomySystem.getInstance();
    
    /**
     * Main economy command handler
     */
    public static void handleEconomyCommand(ServerPlayer player, String[] args) {
        if (args.length == 0) {
            showHelp(player);
            return;
        }
        
        String subcommand = args[0].toLowerCase();
        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
        
        switch (subcommand) {
            case "balance":
                showBalance(player);
                break;
            case "pay":
                payPlayer(player, subArgs);
                break;
            case "give":
                givePlayer(player, subArgs);
                break;
            case "activities":
                listActivities(player, subArgs);
                break;
            case "profile":
                showProfile(player);
                break;
            case "top":
                showTopEarners(player);
                break;
            case "market":
                showMarketInfo(player);
                break;
            case "boost":
                boostCommand(player, subArgs);
                break;
            default:
                player.sendSystemMessage(Component.literal("§cUnknown subcommand: " + subcommand));
                showHelp(player);
        }
    }
    
    private static boolean isAdmin(ServerPlayer player) {
        return player.createCommandSourceStack().permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_ADMIN);
    }
    
    /**
     * Find an online player by name (case-insensitive), or null
     */
    private static ServerPlayer findOnlinePlayer(ServerPlayer asker, String name) {
        for (ServerPlayer p : asker.level().getServer().getPlayerList().getPlayers()) {
            if (p.getName().getString().equalsIgnoreCase(name)) {
                return p;
            }
        }
        return null;
    }
    
    /**
     * Show player balance
     */
    private static void showBalance(ServerPlayer player) {
        double balance = economy.getBalance(player.getUUID());
        player.sendSystemMessage(
            Component.literal(String.format("§b💰 Your Balance: §e$%.0f emeralds", balance)));
    }
    
    /**
     * Pay another (online) player
     * /economy pay <player> <amount>
     */
    private static void payPlayer(ServerPlayer player, String[] args) {
        if (args.length < 2) {
            player.sendSystemMessage(Component.literal("§cUsage: /economy pay <player> <amount>"));
            return;
        }
        
        String targetName = args[0];
        double amount;
        
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            player.sendSystemMessage(Component.literal("§cInvalid amount!"));
            return;
        }
        
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            player.sendSystemMessage(Component.literal("§cAmount must be a positive number!"));
            return;
        }
        
        ServerPlayer target = findOnlinePlayer(player, targetName);
        if (target == null) {
            player.sendSystemMessage(Component.literal("§cPlayer not found online: " + targetName));
            return;
        }
        
        if (target.getUUID().equals(player.getUUID())) {
            player.sendSystemMessage(Component.literal("§cYou can't pay yourself!"));
            return;
        }
        
        if (!economy.transfer(player.getUUID(), target.getUUID(), amount)) {
            player.sendSystemMessage(Component.literal("§cInsufficient funds!"));
            return;
        }
        
        String senderName = player.getName().getString();
        String receiverName = target.getName().getString();
        player.sendSystemMessage(
            Component.literal(String.format("§aSent §e$%.0f §ato §f%s", amount, receiverName)));
        target.sendSystemMessage(
            Component.literal(String.format("§aYou received §e$%.0f §afrom §f%s", amount, senderName)));
    }
    
    /**
     * Admin: give money to an online player
     * /economy give <player> <amount>
     */
    private static void givePlayer(ServerPlayer player, String[] args) {
        if (!isAdmin(player)) {
            player.sendSystemMessage(Component.literal("§cYou don't have permission for this!"));
            return;
        }
        if (args.length < 2) {
            player.sendSystemMessage(Component.literal("§cUsage: /economy give <player> <amount>"));
            return;
        }
        
        double amount;
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            player.sendSystemMessage(Component.literal("§cInvalid amount!"));
            return;
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            player.sendSystemMessage(Component.literal("§cAmount must be a positive number!"));
            return;
        }
        
        ServerPlayer target = findOnlinePlayer(player, args[0]);
        if (target == null) {
            player.sendSystemMessage(Component.literal("§cPlayer not found online: " + args[0]));
            return;
        }
        
        economy.addFunds(target.getUUID(), amount);
        player.sendSystemMessage(
            Component.literal(String.format("§aGave §e$%.0f §ato §f%s", amount, target.getName().getString())));
        if (!target.getUUID().equals(player.getUUID())) {
            target.sendSystemMessage(
                Component.literal(String.format("§aYou received §e$%.0f", amount)));
        }
    }
    
    /**
     * List available activities
     * /economy activities [category]
     */
    private static void listActivities(ServerPlayer player, String[] args) {
        player.sendSystemMessage(Component.literal("§b=== Available Activities ==="));
        
        if (args.length > 0) {
            // List activities by category
            try {
                JobCategory category = JobCategory.valueOf(args[0].toUpperCase());
                List<EconomyActivity> activities = economy.getActivitiesByCategory(category);
                
                for (EconomyActivity activity : activities) {
                    player.sendSystemMessage(
                        Component.literal(String.format(
                            "§7• §f%s §7- §e$%.0f §7- %s",
                            activity.getName(),
                            activity.getBaseReward(),
                            activity.getDescription()
                        )));
                }
            } catch (IllegalArgumentException e) {
                player.sendSystemMessage(Component.literal("§cCategory not found!"));
            }
        } else {
            // Show all categories
            player.sendSystemMessage(Component.literal("§7Job Categories:"));
            for (JobCategory category : JobCategory.values()) {
                int activityCount = economy.getActivitiesByCategory(category).size();
                player.sendSystemMessage(
                    Component.literal(String.format(
                        "§7• %s §7(%d activities) §8- %s",
                        category.getDisplayName(),
                        activityCount,
                        category.getDescription()
                    )));
            }
        }
    }
    
    /**
     * Show player's job profile
     */
    private static void showProfile(ServerPlayer player) {
        PlayerJobProfile profile = economy.getJobProfile(player.getUUID());
        
        player.sendSystemMessage(Component.literal("§b=== Your Job Profile ==="));
        player.sendSystemMessage(
            Component.literal(String.format(
                "§7Activities Completed: §f%d",
                profile.getTotalActivities()
            )));
        player.sendSystemMessage(
            Component.literal(String.format(
                "§7Total Earnings: §e$%.0f",
                profile.getTotalEarnings()
            )));
        player.sendSystemMessage(
            Component.literal(String.format(
                "§7Efficiency: §f%.1f emeralds/activity",
                profile.getEfficiencyScore()
            )));
        
        JobCategory top = profile.getTopCategory();
        if (top != null) {
            player.sendSystemMessage(
                Component.literal(String.format(
                    "§7Top Specialty: %s §7(Level §f%d§7)",
                    top.getDisplayName(),
                    profile.getSpecializationLevel(top)
                )));
        }
        
        // Show all categories
        player.sendSystemMessage(Component.literal("§7Active Categories:"));
        for (JobCategory category : profile.getActivatedCategories()) {
            int count = profile.getActivityCount(category);
            double earnings = profile.getCategoryEarnings(category);
            player.sendSystemMessage(
                Component.literal(String.format(
                    "§7• %s §7- %d activities, §e$%.0f earned",
                    category.getDisplayName(),
                    count,
                    earnings
                )));
        }
    }
    
    /**
     * Show top earners
     */
    private static void showTopEarners(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§b=== Top Earners ==="));
        player.sendSystemMessage(Component.literal("§7Feature coming soon!"));
    }
    
    /**
     * Show market info
     */
    private static void showMarketInfo(ServerPlayer player) {
        int participants = economy.getParticipatingPlayers();
        double totalCurrency = economy.getTotalCurrencyInCirculation();
        
        player.sendSystemMessage(Component.literal("§b=== Economy Status ==="));
        player.sendSystemMessage(
            Component.literal(String.format(
                "§7Players Participating: §f%d",
                participants
            )));
        player.sendSystemMessage(
            Component.literal(String.format(
                "§7Total Currency in Circulation: §e$%.0f",
                totalCurrency
            )));
        player.sendSystemMessage(
            Component.literal(String.format(
                "§7Average per Player: §e$%.0f",
                participants > 0 ? totalCurrency / participants : 0
            )));
    }
    
    /**
     * Boost command (admin only)
     */
    private static void boostCommand(ServerPlayer player, String[] args) {
        // Admin only
        if (isAdmin(player)) {
            player.sendSystemMessage(Component.literal("§eEconomy boost commands coming soon!"));
        } else {
            player.sendSystemMessage(Component.literal("§cYou don't have permission for this!"));
        }
    }
    
    /**
     * Show help
     */
    private static void showHelp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§b=== Economy Commands ==="));
        player.sendSystemMessage(Component.literal("§f/economy balance§7 - Check your balance"));
        player.sendSystemMessage(Component.literal("§f/economy pay <player> <amount>§7 - Send emeralds to player"));
        player.sendSystemMessage(Component.literal("§f/economy activities [category]§7 - List activities"));
        player.sendSystemMessage(Component.literal("§f/economy profile§7 - View your job profile"));
        player.sendSystemMessage(Component.literal("§f/economy top§7 - View top earners"));
        player.sendSystemMessage(Component.literal("§f/economy market§7 - View economy status"));
        if (isAdmin(player)) {
            player.sendSystemMessage(Component.literal("§f/economy give <player> <amount>§7 - (admin) Give emeralds"));
        }
    }
}
