package com.labwork1.factory;

import com.labwork1.domain.DebitAccount;
import com.labwork1.domain.CreditAccount;
import com.labwork1.domain.DepositAccount;

/**
 * Initializes account factories for all account types.
 * Registers factories for debit, deposit, and credit accounts.
 * Should be called once at application startup.
 */
public class AccountFactoryInitializer {
    /**
     * Private constructor to prevent instantiation.
     * This is a utility class with only static methods.
     */
    private AccountFactoryInitializer() {
    }

    /**
     * Initializes and registers all account factories.
     * Registers factories for:
     * - Debit accounts
     * - Credit accounts (requires credit limit)
     * - Deposit accounts (requires deposit amount and term)
     */
    public static void initialize() {
        AccountFactoryRegistry registry = AccountFactoryRegistry.getInstance();

        registry.registerFactory("debit", (accountId, owner, bank, params) ->
                new DebitAccount(accountId, owner, bank, params.getInitialBalance())
        );

        registry.registerFactory("credit", (accountId, owner, bank, params) -> {
            if (params.getCreditLimit() == null) {
                throw new IllegalArgumentException("Credit limit is required for credit accounts");
            }
            return new CreditAccount(accountId, owner, bank,
                    params.getCreditLimit(),
                    params.getInitialBalance());
        });

        registry.registerFactory("deposit", (accountId, owner, bank, params) -> {
            if (params.getDepositAmount() == null || params.getDepositMonths() == null) {
                throw new IllegalArgumentException("Deposit amount and months are required for deposit accounts");
            }
            return new DepositAccount(accountId, owner, bank,
                    params.getDepositAmount(),
                    params.getDepositMonths());
        });
    }
}

