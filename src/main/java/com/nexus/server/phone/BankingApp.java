package com.nexus.server.phone;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import com.nexus.server.economy.*;

/**
 * Banking app - check balance, transfer money, manage loans
 */
public class BankingApp extends PhoneApp {
    private final AccountSystem accountSystem;
    private final BankingSystem bankingSystem;
    
    public BankingApp() {
        super("banking", "Banking", "Manage your finances", "🏦");
        this.accountSystem = AccountSystem.getInstance();
        this.bankingSystem = BankingSystem.getInstance();
    }
    
    @Override
    public void openApp(ServerPlayer player) {
        double balance = accountSystem.getBalance(player.getUUID());
        BankingSystem.Loan loan = bankingSystem.getLoan(player.getUUID());
        
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b╔═══════════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§b║ 🏦 Banking"));
        player.sendSystemMessage(Component.literal("§b╠═══════════════════════════════╣"));
        player.sendSystemMessage(Component.literal(String.format("§b║ §eBalance: §f$%.2f", balance)));
        
        if (loan != null) {
            player.sendSystemMessage(Component.literal(String.format(
                "§b║ §cLoan: §f$%.2f / $%.2f (%.1f%%)",
                loan.getAmountRepaid(),
                loan.getTotalRepayment(),
                loan.getRepaymentProgress()
            )));
        } else {
            player.sendSystemMessage(Component.literal("§b║ §aNo active loans"));
        }
        
        player.sendSystemMessage(Component.literal("§b║"));
        player.sendSystemMessage(Component.literal("§b║ §7Commands:"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone banking balance"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone banking transfer <player> <amount>"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone banking loan <amount> <days>"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone banking repay <amount>"));
        player.sendSystemMessage(Component.literal("§b║ §f/phone banking history"));
        player.sendSystemMessage(Component.literal("§b╚═══════════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
    
    @Override
    public void handleInput(ServerPlayer player, String action, String... args) {
        switch (action.toLowerCase()) {
            case "balance":
                showBalance(player);
                break;
            case "transfer":
                if (args.length >= 2) {
                    transfer(player, args[0], args[1]);
                } else {
                    player.sendSystemMessage(Component.literal("§cUsage: /phone banking transfer <player> <amount>"));
                }
                break;
            case "loan":
                if (args.length >= 2) {
                    requestLoan(player, args[0], args[1]);
                } else {
                    player.sendSystemMessage(Component.literal("§cUsage: /phone banking loan <amount> <days>"));
                }
                break;
            case "repay":
                if (args.length >= 1) {
                    repayLoan(player, args[0]);
                } else {
                    player.sendSystemMessage(Component.literal("§cUsage: /phone banking repay <amount>"));
                }
                break;
            case "history":
                showHistory(player);
                break;
            default:
                player.sendSystemMessage(Component.literal("§cUnknown banking action"));
        }
    }
    
    private void showBalance(ServerPlayer player) {
        double balance = accountSystem.getBalance(player.getUUID());
        player.sendSystemMessage(Component.literal(String.format("§b💰 Your Balance: §e$%.2f", balance)));
    }
    
    private void transfer(ServerPlayer player, String recipientName, String amountStr) {
        try {
            double amount = Double.parseDouble(amountStr);
            player.sendSystemMessage(Component.literal("§eTransfer feature coming soon!"));
        } catch (NumberFormatException e) {
            player.sendSystemMessage(Component.literal("§cInvalid amount!"));
        }
    }
    
    private void requestLoan(ServerPlayer player, String amountStr, String daysStr) {
        try {
            double amount = Double.parseDouble(amountStr);
            int days = Integer.parseInt(daysStr);
            
            BankingSystem.Loan loan = bankingSystem.createLoan(player.getUUID(), amount, days);
            if (loan != null) {
                player.sendSystemMessage(Component.literal(String.format(
                    "§aLoan approved! Borrowed: $%.2f, Total repay: $%.2f over %d days",
                    loan.getPrincipal(),
                    loan.getTotalRepayment(),
                    days
                )));
            } else {
                player.sendSystemMessage(Component.literal("§cYou already have an active loan!"));
            }
        } catch (NumberFormatException e) {
            player.sendSystemMessage(Component.literal("§cInvalid amount or days!"));
        }
    }
    
    private void repayLoan(ServerPlayer player, String amountStr) {
        try {
            double amount = Double.parseDouble(amountStr);
            if (bankingSystem.repayLoan(player.getUUID(), amount)) {
                player.sendSystemMessage(Component.literal(String.format("§aRepaid §e$%.2f §atoward loan", amount)));
            } else {
                player.sendSystemMessage(Component.literal("§cInsufficient funds or no active loan!"));
            }
        } catch (NumberFormatException e) {
            player.sendSystemMessage(Component.literal("§cInvalid amount!"));
        }
    }
    
    private void showHistory(ServerPlayer player) {
        var transactions = accountSystem.getTransactionHistory(player.getUUID());
        player.sendSystemMessage(Component.literal("§b=== Recent Transactions ==="));
        
        for (AccountSystem.Transaction tx : transactions.stream().limit(10).toList()) {
            player.sendSystemMessage(Component.literal(String.format(
                "§7[%s] §f%s: §e$%.2f",
                tx.getType(),
                tx.getDescription(),
                tx.getAmount()
            )));
        }
    }
}
