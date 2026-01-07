package com.labwork1.domain;

import com.labwork1.domain.Transaction;

import java.util.UUID;

/**
 * Credit account implementation.
 * Account with credit limit allowing negative balance.
 * No interest on balance. Fixed commission charged monthly if balance is negative.
 * Can go into negative up to the credit limit.
 */
public class CreditAccount extends Account {
    private final double creditLimit;
    private double commission;

    /**
     * Creates a new credit account.
     *
     * @param accountId Unique account identifier
     * @param owner Client who owns the account
     * @param bank Bank that owns the account
     * @param creditLimit Maximum negative balance allowed
     * @param initialBalance Initial account balance
     */
    public CreditAccount(String accountId, Client owner, Bank bank,
                        double creditLimit, double initialBalance) {
        super(accountId, owner, bank, initialBalance);
        this.creditLimit = creditLimit;
        this.commission = bank.getCreditCommission();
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

        if (balance - amount < -creditLimit) {
            throw new IllegalArgumentException(
                    "Exceeds credit limit. Available: " + (creditLimit + balance)
            );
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

        if (balance - amount < -creditLimit) {
            throw new IllegalArgumentException(
                    "Exceeds credit limit. Available: " + (creditLimit + balance)
            );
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
        this.commission = bank.getCreditCommission();

        if (balance < 0 && commission > 0) {
            balance -= commission;
        }
    }

    /**
     * Gets the credit limit for this account.
     *
     * @return Credit limit amount
     */
    public double getCreditLimit() {
        return creditLimit;
    }
}

