package com.labwork1.domain;

import java.util.List;

/**
 * Interface representing a bank account.
 * Defines common operations for all account types: debit, deposit, and credit.
 */
public interface IAccount {
    /**
     * Gets the unique account identifier.
     *
     * @return Account ID
     */
    String getAccountId();

    /**
     * Gets the account owner (client).
     *
     * @return Client who owns this account
     */
    Client getOwner();

    /**
     * Gets the current account balance.
     *
     * @return Current balance
     */
    double getBalance();

    /**
     * Gets the bank that owns this account.
     *
     * @return Bank instance
     */
    Bank getBank();

    /**
     * Gets the transaction history for this account.
     *
     * @return List of transactions
     */
    List<Transaction> getTransactionHistory();

    /**
     * Checks if the account is suspicious.
     * Suspicious accounts have withdrawal and transfer limits.
     *
     * @return true if account is suspicious, false otherwise
     */
    boolean isSuspicious();

    /**
     * Deposits money into the account.
     *
     * @param amount Amount to deposit (must be positive)
     * @return Transaction object representing the deposit
     * @throws IllegalArgumentException if amount is not positive
     */
    Transaction deposit(double amount);

    /**
     * Withdraws money from the account.
     * Implementation depends on account type (debit, deposit, credit).
     *
     * @param amount Amount to withdraw (must be positive)
     * @return Transaction object representing the withdrawal
     * @throws IllegalArgumentException if amount is not positive or withdrawal is not allowed
     */
    Transaction withdraw(double amount);

    /**
     * Transfers money from this account to another account.
     *
     * @param targetAccount Target account to transfer to
     * @param amount Amount to transfer (must be positive)
     * @return Transaction object representing the transfer
     * @throws IllegalArgumentException if amount is not positive or transfer is not allowed
     */
    Transaction transfer(IAccount targetAccount, double amount);

    /**
     * Applies monthly interest or commission.
     * For debit and deposit accounts: pays accumulated interest.
     * For credit accounts: charges commission if balance is negative.
     */
    void applyInterestOrCommission();

    /**
     * Cancels a transaction by its ID.
     * Reverses the transaction and updates account balance.
     *
     * @param transactionId ID of the transaction to cancel
     * @return true if transaction was cancelled, false if not found or already cancelled
     */
    boolean cancelTransfer(String transactionId);

    /**
     * Updates the suspicious status based on the owner's information.
     * Should be called when client information is updated.
     */
    void updateSuspicious();
}

