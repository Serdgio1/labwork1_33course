package com.labwork1.domain;

import com.labwork1.domain.Transaction;

import java.util.UUID;

/**
 * Debit account implementation.
 * Regular account with fixed interest rate on balance.
 * Money can be withdrawn at any time, cannot go negative.
 * No commissions. Interest is accumulated daily and paid monthly.
 */
public class DebitAccount extends Account {
    private double interestRate;
    private double dailyInterest;

    /**
     * Creates a new debit account.
     *
     * @param accountId Unique account identifier
     * @param owner Client who owns the account
     * @param bank Bank that owns the account
     * @param initialBalance Initial account balance
     */
    public DebitAccount(String accountId, Client owner, Bank bank, double initialBalance) {
        super(accountId, owner, bank, initialBalance);
        this.interestRate = bank.getDebitInterestRate();
        this.dailyInterest = 0.0;
    }

    @Override
    public Transaction withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        if (isSuspicious && amount > bank.getSuspiciousAccountLimit()) {
            throw new IllegalArgumentException(
                    "Cannot withdraw more than " + bank.getSuspiciousAccountLimit() +
                            " from suspicious account"
            );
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
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        if (targetAccount == null) {
            throw new IllegalArgumentException("Target account cannot be null");
        }

        if (isSuspicious && amount > bank.getSuspiciousAccountLimit()) {
            throw new IllegalArgumentException(
                    "Cannot transfer more than " + bank.getSuspiciousAccountLimit() +
                            " from suspicious account"
            );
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
        double dailyRate = interestRate / 365.0 / 100.0;
        dailyInterest += balance * dailyRate;

        balance += dailyInterest;
        dailyInterest = 0.0;
    }

    /**
     * Accumulates daily interest.
     * Called each day by the central bank to accumulate interest.
     * Interest is calculated as: (annual rate / 365) * current balance.
     */
    public void accumulateDailyInterest() {
        double dailyRate = interestRate / 365.0 / 100.0;
        dailyInterest += balance * dailyRate;
    }
}

