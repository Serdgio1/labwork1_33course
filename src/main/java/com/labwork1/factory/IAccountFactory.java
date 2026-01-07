package com.labwork1.factory;

import com.labwork1.domain.IAccount;
import com.labwork1.domain.Client;
import com.labwork1.domain.Bank;

/**
 * Functional interface for creating account instances.
 * Used in factory pattern for account creation without switch statements.
 */
@FunctionalInterface
public interface IAccountFactory {
    /**
     * Creates an account instance based on the provided parameters.
     *
     * @param accountId Unique account identifier
     * @param owner Client who owns the account
     * @param bank Bank that owns the account
     * @param params Account creation parameters
     * @return Created account instance
     * @throws IllegalArgumentException if parameters are invalid
     */
    IAccount create(String accountId, Client owner, Bank bank, AccountCreationParams params);
}

