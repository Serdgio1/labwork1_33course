package com.labwork1.domain;

/**
 * Represents a financial transaction in the banking system.
 * Transactions can be deposits, withdrawals, or transfers between accounts.
 * Transactions can be cancelled if needed.
 */
public class Transaction {
    private final String transactionId;
    private final IAccount sourceAccount;
    private final IAccount targetAccount;
    private final double amount;
    private final TransactionType type;
    private boolean cancelled;

    /**
     * Types of transactions supported by the system.
     */
    public enum TransactionType {
        /** Deposit transaction - money is added to an account */
        DEPOSIT,
        /** Withdrawal transaction - money is removed from an account */
        WITHDRAW,
        /** Transfer transaction - money is moved between accounts */
        TRANSFER
    }

    /**
     * Creates a new transaction.
     *
     * @param transactionId Unique transaction identifier
     * @param sourceAccount Source account (null for deposits)
     * @param targetAccount Target account (null for withdrawals)
     * @param amount Transaction amount
     * @param type Type of transaction
     */
    public Transaction(String transactionId, IAccount sourceAccount, IAccount targetAccount, double amount, TransactionType type) {
        this.transactionId = transactionId;
        this.sourceAccount = sourceAccount;
        this.targetAccount = targetAccount;
        this.amount = amount;
        this.type = type;
        this.cancelled = false;
    }

    /**
     * Gets the transaction identifier.
     *
     * @return Transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Gets the source account.
     *
     * @return Source account, or null for deposits
     */
    public IAccount getSourceAccount() {
        return sourceAccount;
    }

    /**
     * Gets the target account.
     *
     * @return Target account, or null for withdrawals
     */
    public IAccount getTargetAccount() {
        return targetAccount;
    }

    /**
     * Gets the transaction amount.
     *
     * @return Amount
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Gets the transaction type.
     *
     * @return Transaction type
     */
    public TransactionType getType() {
        return type;
    }

    /**
     * Checks if the transaction has been cancelled.
     *
     * @return true if cancelled, false otherwise
     */
    public boolean isCancelled() {
        return cancelled;
    }

    /**
     * Sets the cancelled status of the transaction.
     *
     * @param cancelled true to mark as cancelled, false otherwise
     */
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + transactionId + '\'' +
                ", type=" + type +
                ", amount=" + amount +
                ", cancelled=" + cancelled +
                '}';
    }
}

