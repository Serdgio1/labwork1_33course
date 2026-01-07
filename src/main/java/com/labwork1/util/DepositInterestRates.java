package com.labwork1.util;

/**
 * Represents interest rates for deposit accounts based on deposit amount.
 * Different rates apply to different deposit amount ranges.
 */
public class DepositInterestRates {
    private final double rateLow;
    private final double rateMedium;
    private final double rateHigh;

    /**
     * Creates deposit interest rates for different amount ranges.
     *
     * @param rateLow Rate for deposits less than 50,000
     * @param rateMedium Rate for deposits from 50,000 to 100,000
     * @param rateHigh Rate for deposits greater than 100,000
     */
    public DepositInterestRates(double rateLow, double rateMedium, double rateHigh) {
        this.rateLow = rateLow;
        this.rateMedium = rateMedium;
        this.rateHigh = rateHigh;
    }

    /**
     * Gets the interest rate for the given deposit amount.
     *
     * @param amount Deposit amount
     * @return Interest rate based on amount range
     */
    public double getRateForAmount(double amount) {
        if (amount < 50000) {
            return rateLow;
        } else if (amount < 100000) {
            return rateMedium;
        } else {
            return rateHigh;
        }
    }

    /**
     * Gets the low interest rate (for deposits &lt; 50,000).
     *
     * @return Low rate
     */
    public double getRateLow() {
        return rateLow;
    }

    /**
     * Gets the medium interest rate (for deposits 50,000 - 100,000).
     *
     * @return Medium rate
     */
    public double getRateMedium() {
        return rateMedium;
    }

    /**
     * Gets the high interest rate (for deposits &gt; 100,000).
     *
     * @return High rate
     */
    public double getRateHigh() {
        return rateHigh;
    }
}

