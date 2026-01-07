package com.labwork1.service;

import java.time.LocalDate;

/**
 * Manages virtual time for the banking system.
 * Allows time acceleration without using real timers.
 * Uses singleton pattern to ensure single time instance across the system.
 */
public class TimeManager {
    private static TimeManager instance;
    private LocalDate currentDate;

    private TimeManager() {
        this.currentDate = LocalDate.now();
    }

    /**
     * Gets the singleton instance of TimeManager.
     *
     * @return TimeManager instance
     */
    public static TimeManager getInstance() {
        if (instance == null) {
            instance = new TimeManager();
        }
        return instance;
    }

    /**
     * Gets the current virtual date.
     *
     * @return Current date
     */
    public LocalDate getCurrentDate() {
        return currentDate;
    }

    /**
     * Skips the specified number of days forward.
     *
     * @param days Number of days to skip
     */
    public void skipDays(int days) {
        currentDate = currentDate.plusDays(days);
    }

    /**
     * Skips the specified number of months forward.
     *
     * @param months Number of months to skip
     */
    public void skipMonths(int months) {
        currentDate = currentDate.plusMonths(months);
    }

    /**
     * Skips the specified number of years forward.
     *
     * @param years Number of years to skip
     */
    public void skipYears(int years) {
        currentDate = currentDate.plusYears(years);
    }

    /**
     * Resets the virtual time to the current real date.
     */
    public void reset() {
        this.currentDate = LocalDate.now();
    }
}

