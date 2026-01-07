package com.labwork1.domain;

import com.labwork1.util.IdGenerator;
import com.labwork1.util.DepositInterestRates;
import com.labwork1.factory.AccountFactoryRegistry;
import com.labwork1.factory.AccountCreationParams;
import com.labwork1.notification.NotificationObserver;
import com.labwork1.domain.CreditAccount;
import com.labwork1.domain.DepositAccount;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a bank in the banking system.
 * Manages clients, accounts, interest rates, commissions, and notifications.
 * Implements Observer Pattern for notifying clients about changes.
 */
public class Bank {
    private final String bankId;
    private final String bankName;
    private final List<Client> clients;
    private final List<IAccount> accounts;
    private int clientCounter;

    private double suspiciousAccountLimit;
    private double debitInterestRate;
    private double creditCommission;
    private DepositInterestRates depositRates;

    private Map<String, List<NotificationObserver>> subscribers;

    /**
     * Creates a new bank.
     *
     * @param bankId Unique bank identifier
     * @param bankName Bank name
     */
    public Bank(String bankId, String bankName) {
        this.bankId = bankId;
        this.bankName = bankName;
        this.clients = new ArrayList<>();
        this.accounts = new ArrayList<>();
        this.clientCounter = 0;
        this.suspiciousAccountLimit = 10000.0;
        this.debitInterestRate = 0.0;
        this.creditCommission = 0.0;
        this.subscribers = new HashMap<>();
    }

    /**
     * Gets the bank identifier.
     *
     * @return Bank ID
     */
    public String getBankId() {
        return bankId;
    }

    /**
     * Gets the bank name.
     *
     * @return Bank name
     */
    public String getName() {
        return bankName;
    }

    /**
     * Gets all clients of this bank.
     *
     * @return List of clients
     */
    public List<Client> getClients() {
        return clients;
    }

    /**
     * Gets all accounts of this bank.
     *
     * @return List of accounts
     */
    public List<IAccount> getAccounts() {
        return accounts;
    }

    /**
     * Gets the suspicious account limit.
     * Suspicious accounts cannot withdraw/transfer more than this limit.
     *
     * @return Suspicious account limit
     */
    public double getSuspiciousAccountLimit() {
        return suspiciousAccountLimit;
    }

    /**
     * Gets the debit account interest rate (annual percentage).
     *
     * @return Interest rate
     */
    public double getDebitInterestRate() {
        return debitInterestRate;
    }

    /**
     * Gets the credit account commission (fixed amount).
     *
     * @return Commission amount
     */
    public double getCreditCommission() {
        return creditCommission;
    }

    /**
     * Sets the debit account interest rate and notifies subscribers.
     *
     * @param rate Interest rate (annual percentage)
     */
    public void setDebitInterestRate(double rate) {
        double oldRate = this.debitInterestRate;
        this.debitInterestRate = rate;
        notifySubscribers("Debit interest rate changed from " + oldRate + "% to " + rate + "%");
    }

    /**
     * Sets the credit account commission and notifies credit account holders.
     *
     * @param commission Commission amount (fixed sum)
     */
    public void setCreditCommission(double commission) {
        double oldCommission = this.creditCommission;
        this.creditCommission = commission;
        notifyCreditAccountHolders("Credit commission changed from " + oldCommission + " to " + commission);
    }

    /**
     * Sets the deposit interest rates and notifies deposit account holders.
     *
     * @param rates Deposit interest rates
     */
    public void setDepositRates(DepositInterestRates rates) {
        this.depositRates = rates;
        notifyDepositAccountHolders("Deposit interest rates updated: Low=" + rates.getRateLow() +
                "%, Medium=" + rates.getRateMedium() +
                "%, High=" + rates.getRateHigh() + "%");
    }

    /**
     * Sets the suspicious account limit and notifies all subscribers.
     *
     * @param limit New limit amount
     */
    public void setSuspiciousAccountLimit(double limit) {
        double oldLimit = this.suspiciousAccountLimit;
        this.suspiciousAccountLimit = limit;
        notifySubscribers("Suspicious account limit changed from " + oldLimit + " to " + limit);
    }

    /**
     * Gets the deposit interest rates.
     *
     * @return Deposit interest rates
     */
    public DepositInterestRates getDepositRates() {
        return depositRates;
    }

    /**
     * Creates a new client in this bank.
     *
     * @param firstName Client first name
     * @param lastName Client last name
     * @return Created client instance
     */
    public Client createClient(String firstName, String lastName) {
        String clientId = IdGenerator.generateClientId(bankId, clientCounter);
        Client client = new Client(firstName, lastName, clientId);
        clients.add(client);
        clientCounter++;
        return client;
    }

    /**
     * Finds a client by their identifier.
     *
     * @param clientId Client identifier
     * @return Client instance, or null if not found
     */
    public Client findClientById(String clientId) {
        return clients.stream()
                .filter(c -> c.getClientId().equals(clientId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Adds an account to this bank.
     *
     * @param account Account to add
     */
    public void addAccount(IAccount account) {
        accounts.add(account);
    }

    /**
     * Finds an account by its identifier.
     *
     * @param accountId Account identifier
     * @return Account instance, or null if not found
     */
    public IAccount findAccountById(String accountId) {
        return accounts.stream()
                .filter(a -> a.getAccountId().equals(accountId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Creates a new account using the account factory.
     *
     * @param accountType Account type ("debit", "deposit", or "credit")
     * @param client Client who will own the account
     * @param params Account creation parameters
     * @return Created account instance
     */
    public IAccount createAccount(String accountType, Client client, AccountCreationParams params) {
        String accountId = IdGenerator.generateAccountId(
                bankId,
                extractClientNumber(client.getClientId()),
                accountType
        );

        IAccount account = AccountFactoryRegistry.getInstance()
                .createAccount(accountType, accountId, client, this, params);

        accounts.add(account);
        return account;
    }

    /**
     * Extracts the client number from a client ID.
     * Client ID format: BBCC00, where CC is the client number.
     *
     * @param clientId Client identifier
     * @return Client number (0-99)
     */
    private int extractClientNumber(String clientId) {
        return Integer.parseInt(clientId.substring(2, 4));
    }

    /**
     * Subscribes a client to notifications.
     *
     * @param clientId Client identifier
     * @param observer Notification observer
     */
    public void subscribe(String clientId, NotificationObserver observer) {
        subscribers.computeIfAbsent(clientId, k -> new ArrayList<>()).add(observer);
    }

    /**
     * Unsubscribes a client from notifications.
     *
     * @param clientId Client identifier
     * @param observer Notification observer to remove
     */
    public void unsubscribe(String clientId, NotificationObserver observer) {
        List<NotificationObserver> observers = subscribers.get(clientId);
        if (observers != null) {
            observers.remove(observer);
            if (observers.isEmpty()) {
                subscribers.remove(clientId);
            }
        }
    }

    /**
     * Notifies all subscribers about a change.
     *
     * @param message Notification message
     */
    private void notifySubscribers(String message) {
        for (Map.Entry<String, List<NotificationObserver>> entry : subscribers.entrySet()) {
            for (NotificationObserver observer : entry.getValue()) {
                observer.notify(message);
            }
        }
    }

    /**
     * Notifies only clients who have credit accounts.
     *
     * @param message Notification message
     */
    private void notifyCreditAccountHolders(String message) {
        for (IAccount account : accounts) {
            if (account instanceof CreditAccount) {
                String clientId = account.getOwner().getClientId();
                List<NotificationObserver> observers = subscribers.get(clientId);
                if (observers != null) {
                    for (NotificationObserver observer : observers) {
                        observer.notify(message);
                    }
                }
            }
        }
    }

    /**
     * Notifies only clients who have deposit accounts.
     *
     * @param message Notification message
     */
    private void notifyDepositAccountHolders(String message) {
        for (IAccount account : accounts) {
            if (account instanceof DepositAccount) {
                String clientId = account.getOwner().getClientId();
                List<NotificationObserver> observers = subscribers.get(clientId);
                if (observers != null) {
                    for (NotificationObserver observer : observers) {
                        observer.notify(message);
                    }
                }
            }
        }
    }
}

