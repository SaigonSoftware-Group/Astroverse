package com.account.account_service.enums;

import lombok.Getter;

@Getter
public enum AccountLevel {
    MERCURY(0, 100),      // Level 1: Closest to the sun
    VENUS(101, 500),      // Level 2: Second planet
    EARTH(501, 1000),     // Level 3: Our home planet
    MARS(1001, 2000),     // Level 4: The red planet
    JUPITER(2001, 5000),  // Level 5: Largest planet
    SATURN(5001, 10000),  // Level 6: The ringed planet
    URANUS(10001, 20000), // Level 7: Ice giant
    NEPTUNE(20001, 50000);// Level 8: Farthest planet

    private final int minBalance;
    private final int maxBalance;

    AccountLevel(int minBalance, int maxBalance) {
        this.minBalance = minBalance;
        this.maxBalance = maxBalance;
    }

    public static AccountLevel getByBalance(int balance) {
        for (AccountLevel level : AccountLevel.values()) {
            if (balance >= level.minBalance && balance <= level.maxBalance) {
                return level;
            }
        }
        return MERCURY; // Default level
    }

    public boolean canUpgrade(int balance) {
        AccountLevel nextLevel = getNextLevel();
        return nextLevel != null && balance >= nextLevel.minBalance;
    }

    public AccountLevel getNextLevel() {
        int nextOrdinal = this.ordinal() + 1;
        return nextOrdinal < AccountLevel.values().length 
            ? AccountLevel.values()[nextOrdinal] 
            : null;
    }
}