package com.nexus.server.economy;

import java.util.*;

/**
 * Secure account-based banking system (not item-based like emeralds)
 * Money stays in bank, doesn't drop on death
 */
public class AccountSystem {
    private static final AccountSystem INSTANCE = new AccountSystem();
    private final Map<UUID, BankAccount> accounts;
    private final Map<UUID, List<Transaction>> transactionHistory;
    
    private AccountSystem() {
        this.accounts = new HashMap<>();
        this.transactionHistory = new HashMap<>();
    }
    
    public static AccountSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * Get or create player account
     */
    public BankAccount getOrCreateAccount(UUID playerUUID) {
        return accounts.computeIfAbsent(playerUUID, uuid -> new BankAccount(uuid, "Player Account"));
    }
    
    /**
     * Get account balance
     */
    public double getBalance(UUID playerUUID) {
        return getOrCreateAccount(playerUUID).getBalance();
    }
    
    /**
     * Deposit money (never lost)
     */
    public void deposit(UUID playerUUID, double amount, String reason) {
        BankAccount account = getOrCreateAccount(playerUUID);
        account.deposit(amount);
        logTransaction(playerUUID, new Transaction(
            System.currentTimeMillis(),
            "DEPOSIT",
            amount,
            reason,
            account.getBalance()
        ));
    }
    
    /**
     * Withdraw money
     */
    public boolean withdraw(UUID playerUUID, double amount, String reason) {
        BankAccount account = getOrCreateAccount(playerUUID);
        if (account.withdraw(amount)) {
            logTransaction(playerUUID, new Transaction(
                System.currentTimeMillis(),
                "WITHDRAW",
                -amount,
                reason,
                account.getBalance()
            ));
            return true;
        }
        return false;
    }
    
    /**
     * Transfer between players
     */
    public boolean transfer(UUID fromUUID, UUID toUUID, double amount, String reason) {
        if (withdraw(fromUUID, amount, reason + " (sent to player)")) {
            deposit(toUUID, amount, reason + " (received from player)");
            return true;
        }
        return false;
    }
    
    /**
     * Get transaction history
     */
    public List<Transaction> getTransactionHistory(UUID playerUUID) {
        return new ArrayList<>(transactionHistory.getOrDefault(playerUUID, new ArrayList<>()));
    }
    
    /**
     * Log transaction
     */
    private void logTransaction(UUID playerUUID, Transaction transaction) {
        transactionHistory.computeIfAbsent(playerUUID, uuid -> new ArrayList<>())
            .add(transaction);
    }
    
    /**
     * Get top 10 richest players
     */
    public List<UUID> getTopPlayers(int count) {
        return accounts.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue().getBalance(), a.getValue().getBalance()))
            .limit(count)
            .map(Map.Entry::getKey)
            .toList();
    }
    
    /**
     * Get total money in circulation
     */
    public double getTotalMoney() {
        return accounts.values().stream()
            .mapToDouble(BankAccount::getBalance)
            .sum();
    }
    
    /**
     * Get account info
     */
    public BankAccount getAccount(UUID playerUUID) {
        return accounts.get(playerUUID);
    }
    
    /**
     * Individual bank account
     */
    public static class BankAccount {
        private final UUID ownerUUID;
        private final String accountName;
        private double balance;
        private double interestAccumulated;
        
        public BankAccount(UUID ownerUUID, String accountName) {
            this.ownerUUID = ownerUUID;
            this.accountName = accountName;
            this.balance = 0;
            this.interestAccumulated = 0;
        }
        
        public void deposit(double amount) {
            this.balance += amount;
        }
        
        public boolean withdraw(double amount) {
            if (balance >= amount) {
                balance -= amount;
                return true;
            }
            return false;
        }
        
        public double getBalance() {
            return balance;
        }
        
        public void addInterest(double amount) {
            this.interestAccumulated += amount;
        }
        
        public double claimInterest() {
            double interest = interestAccumulated;
            interestAccumulated = 0;
            balance += interest;
            return interest;
        }
        
        public String getAccountName() {
            return accountName;
        }
        
        public UUID getOwnerUUID() {
            return ownerUUID;
        }
    }
    
    /**
     * Transaction record
     */
    public static class Transaction {
        private final long timestamp;
        private final String type; // DEPOSIT, WITHDRAW, TRANSFER, LOAN, BUSINESS
        private final double amount;
        private final String description;
        private final double balanceAfter;
        
        public Transaction(long timestamp, String type, double amount, String description, double balanceAfter) {
            this.timestamp = timestamp;
            this.type = type;
            this.amount = amount;
            this.description = description;
            this.balanceAfter = balanceAfter;
        }
        
        public long getTimestamp() {
            return timestamp;
        }
        
        public String getType() {
            return type;
        }
        
        public double getAmount() {
            return amount;
        }
        
        public String getDescription() {
            return description;
        }
        
        public double getBalanceAfter() {
            return balanceAfter;
        }
        
        @Override
        public String toString() {
            return String.format("[%s] %s: $%.2f | Description: %s", type, description, amount, balanceAfter);
        }
    }
}
