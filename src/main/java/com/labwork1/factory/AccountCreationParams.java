package com.labwork1.factory;

/**
 * Parameters for creating different types of accounts.
 * Uses builder pattern for flexible account creation.
 */
public class AccountCreationParams {
    private final double initialBalance;
    private Double creditLimit;
    private Double depositAmount;
    private Integer depositMonths;

    /**
     * Creates account creation parameters with initial balance.
     *
     * @param initialBalance Initial account balance
     */
    public AccountCreationParams(double initialBalance) {
        this.initialBalance = initialBalance;
    }

    /**
     * Sets the credit limit for credit accounts.
     *
     * @param creditLimit Credit limit amount
     * @return This instance for method chaining
     */
    public AccountCreationParams withCreditLimit(double creditLimit) {
        this.creditLimit = creditLimit;
        return this;
    }

    /**
     * Sets the deposit amount and term for deposit accounts.
     *
     * @param depositAmount Initial deposit amount
     * @param months Deposit term in months
     * @return This instance for method chaining
     */
    public AccountCreationParams withDepositAmount(double depositAmount, int months) {
        this.depositAmount = depositAmount;
        this.depositMonths = months;
        return this;
    }

    /**
     * Gets the initial balance.
     *
     * @return Initial balance
     */
    public double getInitialBalance() {
        return initialBalance;
    }

    /**
     * Gets the credit limit (for credit accounts).
     *
     * @return Credit limit, or null if not set
     */
    public Double getCreditLimit() {
        return creditLimit;
    }

    /**
     * Gets the deposit amount (for deposit accounts).
     *
     * @return Deposit amount, or null if not set
     */
    public Double getDepositAmount() {
        return depositAmount;
    }

    /**
     * Gets the deposit term in months (for deposit accounts).
     *
     * @return Deposit term in months, or null if not set
     */
    public Integer getDepositMonths() {
        return depositMonths;
    }
}

