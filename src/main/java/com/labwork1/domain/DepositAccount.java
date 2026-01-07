package com.labwork1.domain;

import com.labwork1.domain.Transaction;
import com.labwork1.util.DepositInterestRates;
import com.labwork1.service.TimeManager;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Deposit account implementation.
 * Account with withdrawal restrictions until expiration date.
 * Money cannot be withdrawn or transferred before expiration, but can be deposited.
 * Interest rate depends on initial deposit amount.
 * No commissions. Interest is accumulated daily and paid monthly.
 */
public class DepositAccount extends Account {
    private final double initialAmount;
    private final double interestRate;
    private double dailyInterest;
    private final LocalDate expirationDate;
    private boolean isExpired;

    /**
     * Creates a new deposit account.
     *
     * @param accountId Unique account identifier
     * @param owner Client who owns the account
     * @param bank Bank that owns the account
     * @param initialAmount Initial deposit amount (determines interest rate)
     * @param months Deposit term in months
     * @throws IllegalStateException if deposit interest rates are not set for the bank
     */
    public DepositAccount(String accountId, Client owner, Bank bank,
                          double initialAmount, int months) {
        super(accountId, owner, bank, initialAmount);
        this.initialAmount = initialAmount;

        DepositInterestRates rates = bank.getDepositRates();
        if (rates == null) {
            throw new IllegalStateException("Deposit interest rates not set for bank");
        }
        this.interestRate = rates.getRateForAmount(initialAmount);

        this.dailyInterest = 0.0;
        this.expirationDate = TimeManager.getInstance().getCurrentDate().plusMonths(months);
        this.isExpired = false;
    }

    @Override
    public Transaction withdraw(double amount) {
        checkExpiration();
        if (!isExpired) {
            throw new IllegalArgumentException("Cannot withdraw from deposit before expiration date: " + expirationDate);
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        if (balance < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                this,
                null,
                amount,
                Transaction.TransactionType.WITHDRAW
        );

        this.balance -= amount;
        transactionsHistory.add(transaction);
        return transaction;
    }

    @Override
    protected Transaction transferInternal(Account targetAccount, double amount) {
        checkExpiration();
        if (!isExpired) {
            throw new IllegalArgumentException("Cannot transfer from deposit before expiration date: " + expirationDate);
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        if (targetAccount == null) {
            throw new IllegalArgumentException("Target account cannot be null");
        }

        if (balance < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                this,
                targetAccount,
                amount,
                Transaction.TransactionType.TRANSFER
        );

        this.balance -= amount;
        targetAccount.updateBalance(amount);
        transactionsHistory.add(transaction);
        return transaction;
    }

    @Override
    public void applyInterestOrCommission() {
        checkExpiration();
        balance += dailyInterest;
        dailyInterest = 0.0;
    }

    /**
     * Accumulates daily interest.
     * Called each day by the central bank to accumulate interest.
     * Only accumulates if deposit has not expired.
     */
    public void accumulateDailyInterest() {
        if (!isExpired) {
            double dailyRate = interestRate / 365.0 / 100.0;
            dailyInterest += balance * dailyRate;
        }
    }

    /**
     * Checks if the deposit expiration date has been reached.
     */
    private void checkExpiration() {
        if (!isExpired && (TimeManager.getInstance().getCurrentDate().isAfter(expirationDate) ||
                TimeManager.getInstance().getCurrentDate().isEqual(expirationDate))) {
            isExpired = true;
        }
    }

    /**
     * Checks if the deposit has expired.
     *
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        checkExpiration();
        return isExpired;
    }

    /**
     * Gets the deposit expiration date.
     *
     * @return Expiration date
     */
    public LocalDate getExpirationDate() {
        return expirationDate;
    }
}

