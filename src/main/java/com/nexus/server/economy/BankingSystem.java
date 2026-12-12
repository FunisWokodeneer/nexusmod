package com.nexus.server.economy;

import java.util.*;

/**
 * Loan and savings system
 */
public class BankingSystem {
    private static final BankingSystem INSTANCE = new BankingSystem();
    private final Map<UUID, Loan> activeLoans;
    private final Map<UUID, SavingsAccount> savingsAccounts;
    private static final double INTEREST_RATE = 0.05; // 5% annual
    private static final double LOAN_INTEREST = 0.10; // 10% annual
    
    private BankingSystem() {
        this.activeLoans = new HashMap<>();
        this.savingsAccounts = new HashMap<>();
    }
    
    public static BankingSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * Create a loan
     */
    public Loan createLoan(UUID playerUUID, double amount, int daysToRepay) {
        if (activeLoans.containsKey(playerUUID)) {
            return null; // Only one loan at a time
        }
        
        double interestAmount = amount * (LOAN_INTEREST * (daysToRepay / 365.0));
        double totalRepay = amount + interestAmount;
        
        Loan loan = new Loan(UUID.randomUUID(), playerUUID, amount, totalRepay, daysToRepay);
        activeLoans.put(playerUUID, loan);
        
        // Deposit the loan amount to player account
        AccountSystem.getInstance().deposit(playerUUID, amount, "Loan disbursement ($" + totalRepay + " to repay)");
        
        return loan;
    }
    
    /**
     * Get player's active loan
     */
    public Loan getLoan(UUID playerUUID) {
        return activeLoans.get(playerUUID);
    }
    
    /**
     * Repay loan
     */
    public boolean repayLoan(UUID playerUUID, double amount) {
        Loan loan = activeLoans.get(playerUUID);
        if (loan == null) {
            return false;
        }
        
        if (AccountSystem.getInstance().withdraw(playerUUID, amount, "Loan repayment")) {
            if (loan.repay(amount)) {
                activeLoans.remove(playerUUID);
                AccountSystem.getInstance().deposit(playerUUID, 0, "Loan fully repaid!");
                return true;
            }
            return true; // Partial repayment
        }
        return false; // Insufficient funds
    }
    
    /**
     * Get all active loans
     */
    public Collection<Loan> getActiveLoans() {
        return new HashSet<>(activeLoans.values());
    }
    
    /**
     * Create savings account
     */
    public SavingsAccount getOrCreateSavingsAccount(UUID playerUUID) {
        return savingsAccounts.computeIfAbsent(playerUUID, uuid -> new SavingsAccount(uuid));
    }
    
    /**
     * Calculate monthly interest
     */
    public void calculateMonthlyInterest() {
        for (SavingsAccount account : savingsAccounts.values()) {
            double interest = account.getBalance() * (INTEREST_RATE / 12);
            account.addInterest(interest);
        }
    }
    
    /**
     * Loan data class
     */
    public static class Loan {
        private final UUID loanId;
        private final UUID borrower;
        private final double principalAmount;
        private final double totalRepayment;
        private double amountRepaid;
        private final long createdTime;
        private final int daysToRepay;
        private LoanStatus status;
        
        public Loan(UUID loanId, UUID borrower, double principal, double totalRepay, int daysToRepay) {
            this.loanId = loanId;
            this.borrower = borrower;
            this.principalAmount = principal;
            this.totalRepayment = totalRepay;
            this.amountRepaid = 0;
            this.createdTime = System.currentTimeMillis();
            this.daysToRepay = daysToRepay;
            this.status = LoanStatus.ACTIVE;
        }
        
        public boolean repay(double amount) {
            amountRepaid += amount;
            if (amountRepaid >= totalRepayment) {
                status = LoanStatus.REPAID;
                return true;
            }
            return false;
        }
        
        public double getRemainingBalance() {
            return Math.max(0, totalRepayment - amountRepaid);
        }
        
        public double getRepaymentProgress() {
            return (amountRepaid / totalRepayment) * 100;
        }
        
        public boolean isDefaulted() {
            long daysPassed = (System.currentTimeMillis() - createdTime) / (24 * 60 * 60 * 1000);
            return daysPassed > daysToRepay && status == LoanStatus.ACTIVE;
        }
        
        public UUID getBorrower() { return borrower; }
        public double getPrincipal() { return principalAmount; }
        public double getTotalRepayment() { return totalRepayment; }
        public double getAmountRepaid() { return amountRepaid; }
        public LoanStatus getStatus() { return status; }
    }
    
    /**
     * Savings account
     */
    public static class SavingsAccount {
        private final UUID ownerUUID;
        private double balance;
        private double accumulatedInterest;
        
        public SavingsAccount(UUID ownerUUID) {
            this.ownerUUID = ownerUUID;
            this.balance = 0;
            this.accumulatedInterest = 0;
        }
        
        public void deposit(double amount) {
            balance += amount;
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
            accumulatedInterest += amount;
        }
        
        public double claimInterest() {
            double interest = accumulatedInterest;
            accumulatedInterest = 0;
            balance += interest;
            return interest;
        }
        
        public double getAccumulatedInterest() {
            return accumulatedInterest;
        }
    }
    
    public enum LoanStatus {
        ACTIVE("Active"),
        REPAID("Repaid"),
        DEFAULTED("Defaulted");
        
        private final String displayName;
        
        LoanStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}
