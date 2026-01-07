package com.labwork1.service;

import com.labwork1.domain.Bank;
import com.labwork1.domain.IAccount;
import com.labwork1.domain.DebitAccount;
import com.labwork1.domain.DepositAccount;
import com.labwork1.util.IdGenerator;
import com.labwork1.util.DepositInterestRates;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Central bank that manages all banks in the system.
 * Handles bank creation, time acceleration, and interest/commission processing.
 * Uses singleton pattern to ensure single central bank instance.
 */
public class CentralBank {
    private static CentralBank instance;
    private final List<Bank> banks;
    private final TimeManager timeManager;
    private LocalDate lastInterestPaymentDate;

    private CentralBank() {
        this.banks = new ArrayList<>();
        this.timeManager = TimeManager.getInstance();
        this.lastInterestPaymentDate = timeManager.getCurrentDate();
    }

    /**
     * Gets the singleton instance of CentralBank.
     *
     * @return CentralBank instance
     */
    public static CentralBank getInstance() {
        if (instance == null) {
            instance = new CentralBank();
        }
        return instance;
    }

    /**
     * Creates a new bank with default deposit interest rates (10% for all categories).
     *
     * @param bankName Bank name
     * @return Created bank instance
     */
    public Bank createBank(String bankName) {
        String bankId = IdGenerator.generateBankId();
        Bank bank = new Bank(bankId, bankName);

        DepositInterestRates defaultRates = new DepositInterestRates(10.0, 10.0, 10.0);
        bank.setDepositRates(defaultRates);

        banks.add(bank);
        return bank;
    }

    /**
     * Finds a bank by its identifier.
     *
     * @param bankId Bank identifier
     * @return Bank instance, or null if not found
     */
    public Bank findBankById(String bankId) {
        return banks.stream().filter(bank -> bank.getBankId().equals(bankId)).findFirst().orElse(null);
    }

    /**
     * Finds a bank by its name.
     *
     * @param bankName Bank name
     * @return Bank instance, or null if not found
     */
    public Bank findBankByName(String bankName) {
        return banks.stream().filter(bank -> bank.getName().equals(bankName)).findFirst().orElse(null);
    }

    /**
     * Gets all registered banks.
     *
     * @return List of all banks
     */
    public List<Bank> getAllBanks() {
        return new ArrayList<>(banks);
    }

    /**
     * Finds the bank that owns an account or client by their ID.
     *
     * @param id Account or client ID
     * @return Bank instance, or null if not found
     */
    public Bank findAccountById(String id) {
        String bankId = IdGenerator.extractBankId(id);
        return findBankById(bankId);
    }

    /**
     * Skips the specified number of days and processes interest/commission payments.
     * Processes daily interest accumulation and checks for monthly payments.
     *
     * @param days Number of days to skip
     */
    public void skipDays(int days) {
        LocalDate startDate = timeManager.getCurrentDate();
        timeManager.skipDays(days);
        LocalDate endDate = timeManager.getCurrentDate();

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            processDailyInterest();
            current = current.plusDays(1);
        }

        checkAndPayMonthlyInterest();
    }

    /**
     * Skips the specified number of months and processes interest/commission payments.
     * One month = 30 days (fixed).
     * Processes daily interest for each day and pays monthly interest/commission at month end.
     *
     * @param months Number of months to skip
     */
    public void skipMonths(int months) {
        for (int i = 0; i < months; i++) {
            for (int day = 0; day < 30; day++) {
                processDailyInterest();
                timeManager.skipDays(1);
            }

            payMonthlyInterestAndCommission();
        }
    }

    /**
     * Skips the specified number of years and processes interest/commission payments.
     * One year = 12 months = 360 days (fixed).
     *
     * @param years Number of years to skip
     */
    public void skipYears(int years) {
        for (int i = 0; i < years; i++) {
            skipMonths(12);
        }
    }

    /**
     * Processes daily interest accumulation for all accounts.
     * Called each day to accumulate interest on debit and deposit accounts.
     */
    private void processDailyInterest() {
        for (Bank bank : banks) {
            for (IAccount account : bank.getAccounts()) {
                if (account instanceof DebitAccount) {
                    ((DebitAccount) account).accumulateDailyInterest();
                } else if (account instanceof DepositAccount) {
                    ((DepositAccount) account).accumulateDailyInterest();
                }
            }
        }
    }

    /**
     * Checks if a month boundary has been crossed and pays monthly interest/commission.
     * Compares current date with last payment date to detect month changes.
     */
    private void checkAndPayMonthlyInterest() {
        LocalDate currentDate = timeManager.getCurrentDate();

        if (currentDate.getMonth() != lastInterestPaymentDate.getMonth() ||
                currentDate.getYear() != lastInterestPaymentDate.getYear()) {

            payMonthlyInterestAndCommission();
            lastInterestPaymentDate = currentDate;
        }
    }

    /**
     * Pays monthly interest and commission for all accounts.
     * For debit/deposit accounts: pays accumulated interest.
     * For credit accounts: charges commission if balance is negative.
     */
    private void payMonthlyInterestAndCommission() {
        for (Bank bank : banks) {
            for (IAccount account : bank.getAccounts()) {
                account.applyInterestOrCommission();
            }
        }
    }

    /**
     * Gets the current virtual date.
     *
     * @return Current date
     */
    public LocalDate getCurrentDate() {
        return timeManager.getCurrentDate();
    }
}

