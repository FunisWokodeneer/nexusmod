package com.nexus.server.economy;

import java.util.*;

/**
 * Simplified economy - just bank accounts + businesses
 * No forced job system - players do what they want
 */
public class SimplifiedEconomy {
    private static final SimplifiedEconomy INSTANCE = new SimplifiedEconomy();
    
    private SimplifiedEconomy() {}
    
    public static SimplifiedEconomy getInstance() {
        return INSTANCE;
    }
    
    /**
     * That's it! Players can:
     * 1. Store money in bank (never lost)
     * 2. Create ANY business they want
     * 3. Hire employees
     * 4. Take loans if needed
     * 5. Transfer money to friends
     * 
     * No grinding required. Pure freedom.
     */
}
