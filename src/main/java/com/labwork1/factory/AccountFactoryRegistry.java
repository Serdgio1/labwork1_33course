package com.labwork1.factory;

import com.labwork1.domain.IAccount;
import com.labwork1.domain.Client;
import com.labwork1.domain.Bank;

import java.util.HashMap;
import java.util.Map;

/**
 * Registry for account factories (Registry Pattern).
 * Allows registration and creation of accounts without switch statements.
 * Uses singleton pattern to ensure single registry instance.
 */
public class AccountFactoryRegistry {
    private static AccountFactoryRegistry instance;
    private final Map<String, IAccountFactory> factories;

    private AccountFactoryRegistry() {
        this.factories = new HashMap<>();
    }

    /**
     * Gets the singleton instance of AccountFactoryRegistry.
     *
     * @return Registry instance
     */
    public static AccountFactoryRegistry getInstance() {
        if (instance == null) {
            instance = new AccountFactoryRegistry();
        }
        return instance;
    }

    /**
     * Registers a factory for a specific account type.
     *
     * @param accountType Account type name (e.g., "debit", "deposit", "credit")
     * @param factory Factory implementation for creating accounts of this type
     */
    public void registerFactory(String accountType, IAccountFactory factory) {
        factories.put(accountType.toLowerCase(), factory);
    }

    /**
     * Creates an account using the registered factory for the account type.
     *
     * @param accountType Account type name
     * @param accountId Unique account identifier
     * @param owner Client who owns the account
     * @param bank Bank that owns the account
     * @param params Account creation parameters
     * @return Created account instance
     * @throws IllegalArgumentException if account type is not registered
     */
    public IAccount createAccount(String accountType, String accountId,
                                  Client owner, Bank bank, AccountCreationParams params) {
        IAccountFactory factory = factories.get(accountType.toLowerCase());
        if (factory == null) {
            throw new IllegalArgumentException("Unknown account type: " + accountType);
        }
        return factory.create(accountId, owner, bank, params);
    }

    /**
     * Checks if an account type is registered.
     *
     * @param accountType Account type name
     * @return true if registered, false otherwise
     */
    public boolean isRegistered(String accountType) {
        return factories.containsKey(accountType.toLowerCase());
    }
}

