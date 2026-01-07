package com.labwork1.util;

/**
 * Utility class for generating unique identifiers for banks, clients, and accounts.
 * ID format:
 * - Bank ID: 2 digits (00-99)
 * - Client ID: 6 digits (BBCC00) where BB is bank ID, CC is client number, 00 is client code
 * - Account ID: 6 digits (BBCCAA) where BB is bank ID, CC is client number, AA is account type code
 */
public class IdGenerator {
    /**
     * Private constructor to prevent instantiation.
     * This is a utility class with only static methods.
     */
    private IdGenerator() {
    }

    private static int bankCounter = 0;

    /**
     * Generates a unique 2-digit bank identifier.
     *
     * @return Bank ID in format "00" to "99"
     * @throws IllegalStateException if maximum number of banks (100) is reached
     */
    public static String generateBankId() {
        if (bankCounter >= 100) {
            throw new IllegalStateException("Bank Id can't be greater than 100");
        }
        String bankId = String.format("%02d", bankCounter++);
        return bankId;
    }

    /**
     * Generates a unique 6-digit client identifier.
     * Format: BBCC00 where BB is bank ID, CC is client number, 00 is client code.
     *
     * @param bankId Bank identifier (2 digits)
     * @param clientNumber Client number within bank (0-99)
     * @return Client ID in format "BBCC00"
     * @throws IllegalStateException if parameters are invalid
     */
    public static String generateClientId(String bankId, int clientNumber) {
        if (bankId == null || bankId.isEmpty() || clientNumber < 0 || clientNumber >= 100) {
            throw new IllegalStateException("Client Id can't be generated");
        }
        return String.format("%s%02d00", bankId, clientNumber);
    }

    /**
     * Generates a unique 6-digit account identifier.
     * Format: BBCCAA where BB is bank ID, CC is client number, AA is account type code.
     * Account type codes: 01=debit, 02=deposit, 03=credit
     *
     * @param bankId Bank identifier (2 digits)
     * @param clientNumber Client number within bank (0-99)
     * @param accountType Account type ("debit", "deposit", or "credit")
     * @return Account ID in format "BBCCAA"
     * @throws IllegalArgumentException if parameters are invalid
     */
    public static String generateAccountId(String bankId, int clientNumber, String accountType) {
        if (clientNumber < 0 || clientNumber > 99) {
            throw new IllegalArgumentException("Client number must be between 0 and 99");
        }
        int typeCode = getAccountTypeCode(accountType);
        return String.format("%s%02d%02d", bankId, clientNumber, typeCode);
    }

    /**
     * Gets the account type code for the given account type.
     *
     * @param accountType Account type name
     * @return Type code: 1 for debit, 2 for deposit, 3 for credit
     * @throws IllegalArgumentException if account type is unknown
     */
    private static int getAccountTypeCode(String accountType) {
        return switch (accountType.toLowerCase()) {
            case "debit" -> 1;
            case "deposit" -> 2;
            case "credit" -> 3;
            default -> throw new IllegalArgumentException("Unknown account type: " + accountType);
        };
    }

    /**
     * Extracts the bank ID from a client or account ID.
     *
     * @param id Client or account ID (must be at least 2 characters)
     * @return Bank ID (first 2 digits)
     * @throws IllegalArgumentException if ID format is invalid
     */
    public static String extractBankId(String id) {
        if (id == null || id.length() < 2) {
            throw new IllegalArgumentException("Invalid ID format");
        }
        return id.substring(0, 2);
    }
}

