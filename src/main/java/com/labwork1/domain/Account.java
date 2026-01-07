package com.labwork1.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Abstract base class for all account types.
 * Implements common functionality for debit, deposit, and credit accounts.
 * Provides transaction history, deposit operations, and transaction cancellation.
 */
public abstract class Account implements IAccount {
    protected String accountId;
    protected Client owner;
    protected double balance;
    protected List<Transaction> transactionsHistory;
    protected Bank bank;
    protected boolean isSuspicious;

    /**
     * Creates a new account.
     *
     * @param accountId Unique account identifier
     * @param owner Client who owns the account
     * @param bank Bank that owns the account
     * @param balance Initial account balance
     */
    public Account(String accountId, Client owner, Bank bank, double balance) {
        this.accountId = accountId;
        this.owner = owner;
        this.bank = bank;
        this.balance = balance;
        this.transactionsHistory = new ArrayList<>();
        this.isSuspicious = owner.isSuspicious();
    }

    @Override
    public String getAccountId() {
        return accountId;
    }

    @Override
    public Client getOwner() {
        return owner;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    @Override
    public Bank getBank() {
        return bank;
    }

    @Override
    public List<Transaction> getTransactionHistory() {
        return transactionsHistory;
    }

    @Override
    public boolean isSuspicious() {
        return isSuspicious;
    }

    @Override
    public void updateSuspicious() {
        this.isSuspicious = owner.isSuspicious();
    }

    @Override
    public Transaction deposit(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be a positive number");
        }

        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                null,
                this,
                amount,
                Transaction.TransactionType.DEPOSIT
        );

        this.balance += amount;
        transactionsHistory.add(transaction);
        return transaction;
    }

    @Override
    public abstract Transaction withdraw(double amount) throws IllegalArgumentException;

    @Override
    public Transaction transfer(IAccount targetAccount, double amount) {
        if (!(targetAccount instanceof Account)) {
            throw new IllegalArgumentException("Invalid target account type");
        }
        return transferInternal((Account) targetAccount, amount);
    }

    /**
     * Internal method for transferring money between accounts.
     * Must be implemented by subclasses with account-specific logic.
     *
     * @param targetAccount Target account to transfer to
     * @param amount Amount to transfer
     * @return Transaction object
     */
    protected abstract Transaction transferInternal(Account targetAccount, double amount);

    @Override
    public abstract void applyInterestOrCommission();

    @Override
    public boolean cancelTransfer(String transferId) {
        Transaction transaction = transactionsHistory.stream()
                .filter(t -> t.getTransactionId().equals(transferId))
                .findFirst()
                .orElse(null);

        if (transaction == null) {
            return false;
        }

        if (transaction.isCancelled()) {
            return false;
        }

        switch (transaction.getType()) {
            case DEPOSIT:
                this.balance -= transaction.getAmount();
                break;
            case WITHDRAW:
                this.balance += transaction.getAmount();
                break;
            case TRANSFER:
                this.balance += transaction.getAmount();

                IAccount target = transaction.getTargetAccount();
                if (target != null && target instanceof Account) {
                    ((Account) target).balance -= transaction.getAmount();
                }
                break;
        }

        transaction.setCancelled(true);
        return true;
    }

    /**
     * Adds a transaction to the transaction history.
     *
     * @param transaction Transaction to add
     */
    protected void addTransaction(Transaction transaction) {
        transactionsHistory.add(transaction);
    }

    /**
     * Updates the account balance.
     *
     * @param amount Amount to add (can be negative for subtraction)
     */
    protected void updateBalance(double amount) {
        this.balance += amount;
    }
}

