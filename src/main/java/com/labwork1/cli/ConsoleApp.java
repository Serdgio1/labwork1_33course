package com.labwork1.cli;

import com.labwork1.service.CentralBank;
import com.labwork1.domain.Bank;
import com.labwork1.domain.Client;
import com.labwork1.domain.IAccount;
import com.labwork1.domain.Transaction;
import com.labwork1.util.IdGenerator;
import com.labwork1.util.DepositInterestRates;
import com.labwork1.factory.AccountCreationParams;
import com.labwork1.notification.ConsoleNotificationObserver;
import com.labwork1.notification.NotificationObserver;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.Scanner;
import java.util.concurrent.Callable;

/**
 * Main console application for the banking system.
 * Provides interactive command-line interface using Picocli framework.
 */
@Command(
        name = "Bankapp",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "Banking system application",
        subcommands = {
            CreateClient.class,
            CreateBankClient.class,
            CreateAccount.class,
            AddClientAddress.class,
            AddClientPassport.class,
            Transfer.class,
            Balance.class,
            DepositCommand.class,
            WithdrawCommand.class,
            CancelTransactionCommand.class,
            SetDepositRate.class,
            SetDebitRate.class,
            SetCreditCommission.class,
            SkipTime.class,
            Subscribe.class,
        }
)
public class ConsoleApp implements Runnable {
    private Scanner scanner;
    private CommandLine commandLine;

    /**
     * Creates a new console application instance.
     */
    public ConsoleApp() {
        scanner = new Scanner(System.in);
        commandLine = new CommandLine(this);
        commandLine.setErr(new java.io.PrintWriter(System.err, true));
    }

    @Override
    public void run() {
        System.out.println("=== Banking System ===");
        System.out.println("Type 'help' to see available commands");
        System.out.println("Type 'exit' to quit\n");

        while (true) {
            System.out.print("> ");
            System.out.flush();

            if (!scanner.hasNextLine()) {
                break;
            }

            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }

            if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
                System.out.println("Goodbye!");
                break;
            }

            if (line.equalsIgnoreCase("help")) {
                commandLine.usage(System.out);
                continue;
            }
            try {
                String[] parts = line.split("\\s+");

                java.io.StringWriter errorWriter = new java.io.StringWriter();
                java.io.PrintWriter errorPrintWriter = new java.io.PrintWriter(errorWriter);
                java.io.PrintWriter originalErr = commandLine.getErr();

                try {
                    commandLine.setErr(errorPrintWriter);
                    CommandLine.ParseResult parseResult = commandLine.parseArgs(parts);

                    if (!parseResult.unmatched().isEmpty()) {
                        String unknownCommand = parseResult.unmatched().get(0);
                        System.err.println("Unknown command: " + unknownCommand);
                        System.err.println("Type 'help' to see available commands");
                        continue;
                    }

                    int exitCode = commandLine.execute(parts);

                    String errorOutput = errorWriter.toString();
                    if (!errorOutput.isEmpty()) {
                        String[] errorLines = errorOutput.split("\n");
                        for (String errorLine : errorLines) {
                            if (errorLine.contains("Missing required") ||
                                    errorLine.contains("Error") ||
                                    errorLine.contains("Invalid")) {
                                System.err.println("Error: " + errorLine.trim());
                                break;
                            }
                        }
                    }

                } catch (CommandLine.ParameterException e) {
                    System.err.println("Error: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
                } finally {
                    commandLine.setErr(originalErr);
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }
}

/**
 * Command to create a new client.
 * Supports step-by-step creation: first name and last name are required,
 * address and passport can be added later.
 */
@Command(name = "create-client", description = "Create a new client (step-by-step: first name, last name, then optionally address and passport)")
class CreateClient implements Callable<Integer> {

    @Parameters(index = "0", description = "First name")
    private String firstName;

    @Parameters(index = "1", description = "Last name")
    private String lastName;

    @Option(names = {"-a", "--address"}, description = "Client address (optional)")
    private String address;

    @Option(names = {"-p", "--passport"}, description = "Passport number (optional)")
    private String passportNumber;

    @Option(names = {"-b", "--bank"}, required = true, description = "Bank name where to create client")
    private String bankName;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findBankByName(bankName);
            
            if (bank == null) {
                System.err.println("Error: Bank '" + bankName + "' not found");
                return 1;
            }
            
            Client client = bank.createClient(firstName, lastName);
            
            if (address != null) {
                client.setAddress(address);
            }
            
            if (passportNumber != null) {
                client.setPassportNumber(passportNumber);
            }
            
            System.out.println("Client created successfully:");
            System.out.println("  Client ID: " + client.getClientId());
            System.out.println("  Name: " + firstName + " " + lastName);
            System.out.println("  Bank: " + bankName);
            System.out.println("  Suspicious: " + client.isSuspicious());
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error creating client: " + e.getMessage());
            return 1;
        }
    }
}

/**
 * Command to create a new bank.
 * Banks are created with default deposit interest rates (10% for all categories).
 */
@Command(name = "create-bank", description = "Create a new bank")
class CreateBankClient implements Callable<Integer> {
    @Parameters(index = "0", description = "Bank name")
    private String bankName;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();

            if (centralBank.findBankByName(bankName) != null) {
                System.err.println("Error: Bank '" + bankName + "' already exists");
                return 1;
            }
            
            Bank bank = centralBank.createBank(bankName);
            System.out.println("Bank created successfully:");
            System.out.println("  Bank ID: " + bank.getBankId());
            System.out.println("  Bank Name: " + bank.getName());
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error creating bank: " + e.getMessage());
            return 1;
        }
    }
}

/**
 * Command to create a new account.
 * Supports three account types: debit, deposit, and credit.
 * Different parameters are required for different account types.
 */
@Command(name = "create-account", description = "Create a new account")
class CreateAccount implements Callable<Integer> {

    @Parameters(index = "0", description = "Account type (debit|deposit|credit)")
    private String accountType;

    @Parameters(index = "1", description = "Bank name")
    private String bankName;

    @Parameters(index = "2", description = "Client ID")
    private String clientId;

    @Option(names = {"-l", "--limit"}, description = "Credit limit (required for credit accounts)")
    private Double creditLimit;

    @Option(names = {"-a", "--amount"}, description = "Deposit amount (required for deposit accounts)")
    private Double depositAmount;

    @Option(names = {"-m", "--months"}, description = "Deposit term in months (required for deposit accounts, default: 12)")
    private Integer depositMonths;

    @Override
    public Integer call() throws Exception {
        try {
            String typeLower = accountType.toLowerCase();
            if (!typeLower.equals("debit") && !typeLower.equals("deposit") && !typeLower.equals("credit")) {
                System.err.println("Error: Account type must be 'debit', 'deposit', or 'credit'");
                return 1;
            }

            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findBankByName(bankName);
            
            if (bank == null) {
                System.err.println("Error: Bank '" + bankName + "' not found");
                return 1;
            }
            
            Client client = bank.findClientById(clientId);
            if (client == null) {
                System.err.println("Error: Client with ID '" + clientId + "' not found in bank '" + bankName + "'");
                return 1;
            }

            AccountCreationParams params;

            if (typeLower.equals("credit")) {
                if (creditLimit == null) {
                    System.err.println("Error: Credit limit is required for credit accounts (use --limit)");
                    return 1;
                }
                params = new AccountCreationParams(0.0).withCreditLimit(creditLimit);
            } else if (typeLower.equals("deposit")) {
                if (depositAmount == null) {
                    System.err.println("Error: Deposit amount is required for deposit accounts (use --amount)");
                    return 1;
                }
                int months = depositMonths != null ? depositMonths : 12;
                params = new AccountCreationParams(depositAmount).withDepositAmount(depositAmount, months);
            } else {
                params = new AccountCreationParams(0.0);
            }

            IAccount account = bank.createAccount(typeLower, client, params);
            
            System.out.println("Account created successfully:");
            System.out.println("  Account ID: " + account.getAccountId());
            System.out.println("  Account Type: " + accountType);
            System.out.println("  Client: " + client.getFirstName() + " " + client.getLastName() + " (" + clientId + ")");
            System.out.println("  Bank: " + bankName);
            System.out.println("  Balance: " + account.getBalance());
            System.out.println("  Suspicious: " + account.isSuspicious());
            
            if (creditLimit != null) {
                System.out.println("  Credit Limit: " + creditLimit);
            }
            if (depositAmount != null) {
                System.out.println("  Deposit Amount: " + depositAmount);
                if (depositMonths != null) {
                    System.out.println("  Deposit Term: " + depositMonths + " months");
                }
            }
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error creating account: " + e.getMessage());
            e.printStackTrace();
            return 1;
        }
    }
}

@Command(name = "deposit", description = "Deposit money to an account")
class DepositCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Account ID")
    private String accountId;

    @Parameters(index = "1", description = "Amount to deposit")
    private Double amount;

    @Override
    public Integer call() throws Exception {
        try {
            if (amount <= 0) {
                System.err.println("Error: Deposit amount must be positive");
                return 1;
            }
            
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findAccountById(accountId);
            
            if (bank == null) {
                System.err.println("Error: Account not found");
                return 1;
            }
            
            IAccount account = bank.findAccountById(accountId);
            if (account == null) {
                System.err.println("Error: Account with ID '" + accountId + "' not found");
                return 1;
            }
            
            Transaction transaction = account.deposit(amount);
            
            System.out.println("Deposit successful:");
            System.out.println("  Transaction ID: " + transaction.getTransactionId());
            System.out.println("  Account ID: " + accountId);
            System.out.println("  Amount: " + amount);
            System.out.println("  New Balance: " + account.getBalance());
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error depositing: " + e.getMessage());
            return 1;
        }
    }
}

@Command(name = "transfer", description = "Transfer money between accounts")
class Transfer implements Callable<Integer> {
    @Parameters(index = "0", description = "Source account ID")
    private String fromAccountId;

    @Parameters(index = "1", description = "Target account ID")
    private String toAccountId;

    @Parameters(index = "2", description = "Amount to transfer")
    private Double amount;

    @Override
    public Integer call() throws Exception {
        try {
            if (amount <= 0) {
                System.err.println("Error: Transfer amount must be positive");
                return 1;
            }
            
            if (fromAccountId.equals(toAccountId)) {
                System.err.println("Error: Cannot transfer to the same account");
                return 1;
            }
            
            CentralBank centralBank = CentralBank.getInstance();
            Bank fromBank = centralBank.findAccountById(fromAccountId);
            Bank toBank = centralBank.findAccountById(toAccountId);
            
            if (fromBank == null || toBank == null) {
                System.err.println("Error: One or both accounts not found");
                return 1;
            }
            
            IAccount fromAccount = fromBank.findAccountById(fromAccountId);
            IAccount toAccount = toBank.findAccountById(toAccountId);
            
            if (fromAccount == null) {
                System.err.println("Error: Source account with ID '" + fromAccountId + "' not found");
                return 1;
            }
            
            if (toAccount == null) {
                System.err.println("Error: Target account with ID '" + toAccountId + "' not found");
                return 1;
            }
            
            Transaction transaction = fromAccount.transfer(toAccount, amount);
            
            System.out.println("Transfer successful:");
            System.out.println("  Transaction ID: " + transaction.getTransactionId());
            System.out.println("  From Account: " + fromAccountId + " (Balance: " + fromAccount.getBalance() + ")");
            System.out.println("  To Account: " + toAccountId + " (Balance: " + toAccount.getBalance() + ")");
            System.out.println("  Amount: " + amount);
            
            return 0;
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        } catch (Exception e) {
            System.err.println("Error transferring: " + e.getMessage());
            return 1;
        }
    }
}

@Command(name = "balance", description = "Check account balance")
class Balance implements Callable<Integer> {
    @Parameters(index = "0", description = "Account ID")
    private String accountId;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findAccountById(accountId);
            
            if (bank == null) {
                System.err.println("Error: Account not found");
                return 1;
            }
            
            IAccount account = bank.findAccountById(accountId);
            if (account == null) {
                System.err.println("Error: Account with ID '" + accountId + "' not found");
                return 1;
            }
            
            System.out.println("Account Information:");
            System.out.println("  Account ID: " + account.getAccountId());
            System.out.println("  Balance: " + account.getBalance());
            System.out.println("  Owner: " + account.getOwner().getFirstName() + " " + account.getOwner().getLastName());
            System.out.println("  Bank: " + account.getBank().getName());
            System.out.println("  Suspicious: " + account.isSuspicious());
            System.out.println("  Transactions: " + account.getTransactionHistory().size());
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error getting balance: " + e.getMessage());
            return 1;
        }
    }
}

@Command(name = "withdraw", description = "Withdraw money from an account")
class WithdrawCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Account ID")
    private String accountId;

    @Parameters(index = "1", description = "Amount to withdraw")
    private Double amount;

    @Override
    public Integer call() throws Exception {
        try {
            if (amount <= 0) {
                System.err.println("Error: Withdrawal amount must be positive");
                return 1;
            }
            
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findAccountById(accountId);
            
            if (bank == null) {
                System.err.println("Error: Account not found");
                return 1;
            }
            
            IAccount account = bank.findAccountById(accountId);
            if (account == null) {
                System.err.println("Error: Account with ID '" + accountId + "' not found");
                return 1;
            }
            
            Transaction transaction = account.withdraw(amount);
            
            System.out.println("Withdrawal successful:");
            System.out.println("  Transaction ID: " + transaction.getTransactionId());
            System.out.println("  Account ID: " + accountId);
            System.out.println("  Amount: " + amount);
            System.out.println("  New Balance: " + account.getBalance());
            
            return 0;
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        } catch (Exception e) {
            System.err.println("Error withdrawing: " + e.getMessage());
            return 1;
        }
    }
}

@Command(name = "cancel-transaction", aliases = {"cancel"}, description = "Cancel a transaction")
class CancelTransactionCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Transaction ID")
    private String transactionId;

    @Parameters(index = "1", description = "Account ID (where the transaction was made)")
    private String accountId;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findAccountById(accountId);
            
            if (bank == null) {
                System.err.println("Error: Account not found");
                return 1;
            }
            
            IAccount account = bank.findAccountById(accountId);
            if (account == null) {
                System.err.println("Error: Account with ID '" + accountId + "' not found");
                return 1;
            }
            
            boolean cancelled = account.cancelTransfer(transactionId);
            
            if (cancelled) {
                System.out.println("Transaction cancelled successfully:");
                System.out.println("  Transaction ID: " + transactionId);
                System.out.println("  Account ID: " + accountId);
                System.out.println("  New Balance: " + account.getBalance());
            } else {
                System.err.println("Error: Transaction not found or already cancelled");
                return 1;
            }
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error cancelling transaction: " + e.getMessage());
            return 1;
        }
    }
}

@Command(name = "add-address", description = "Add address to a client (step-by-step client creation)")
class AddClientAddress implements Callable<Integer> {
    
    @Parameters(index = "0", description = "Client ID")
    private String clientId;
    
    @Parameters(index = "1", description = "Address")
    private String address;
    
    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            String bankId = IdGenerator.extractBankId(clientId);
            Bank bank = centralBank.findBankById(bankId);
            
            if (bank == null) {
                System.err.println("Error: Bank not found for client ID");
                return 1;
            }
            
            Client client = bank.findClientById(clientId);
            if (client == null) {
                System.err.println("Error: Client with ID '" + clientId + "' not found");
                return 1;
            }
            
            client.setAddress(address);

            bank.getAccounts().stream()
                .filter(acc -> acc.getOwner().getClientId().equals(clientId))
                .forEach(IAccount::updateSuspicious);
            
            System.out.println("Address added successfully:");
            System.out.println("  Client ID: " + clientId);
            System.out.println("  Address: " + address);
            System.out.println("  Suspicious: " + client.isSuspicious());
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error adding address: " + e.getMessage());
            return 1;
        }
    }
}

@Command(name = "add-passport", description = "Add passport number to a client (step-by-step client creation)")
class AddClientPassport implements Callable<Integer> {
    
    @Parameters(index = "0", description = "Client ID")
    private String clientId;
    
    @Parameters(index = "1", description = "Passport number")
    private String passportNumber;
    
    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            String bankId = IdGenerator.extractBankId(clientId);
            Bank bank = centralBank.findBankById(bankId);
            
            if (bank == null) {
                System.err.println("Error: Bank not found for client ID");
                return 1;
            }
            
            Client client = bank.findClientById(clientId);
            if (client == null) {
                System.err.println("Error: Client with ID '" + clientId + "' not found");
                return 1;
            }
            
            client.setPassportNumber(passportNumber);

            bank.getAccounts().stream()
                .filter(acc -> acc.getOwner().getClientId().equals(clientId))
                .forEach(IAccount::updateSuspicious);
            
            System.out.println("Passport number added successfully:");
            System.out.println("  Client ID: " + clientId);
            System.out.println("  Passport: " + passportNumber);
            System.out.println("  Suspicious: " + client.isSuspicious());
            
            return 0;
        } catch (Exception e) {
            System.err.println("Error adding passport: " + e.getMessage());
            return 1;
        }
    }
}

@Command(name = "set-deposit-rates", description = "Set deposit interest rates (3 rates: low, medium, high)")
class SetDepositRate implements Callable<Integer> {
    @Parameters(index = "0", description = "Bank name")
    private String bankName;

    @Parameters(index = "1", description = "Rate for deposits < 50,000")
    private Double rateLow;

    @Parameters(index = "2", description = "Rate for deposits 50,000 - 100,000")
    private Double rateMedium;

    @Parameters(index = "3", description = "Rate for deposits > 100,000")
    private Double rateHigh;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findBankByName(bankName);

            if (bank == null) {
                System.err.println("Error: Bank with name '" + bankName + "' not found");
                return 1;
            }

            DepositInterestRates rates = new DepositInterestRates(rateLow, rateMedium, rateHigh);
            bank.setDepositRates(rates);
            
            System.out.println("Deposit rates set successfully:");
            System.out.println("  Bank: " + bankName);
            System.out.println("  Rate Low (< 50,000): " + rateLow + "%");
            System.out.println("  Rate Medium (50,000 - 100,000): " + rateMedium + "%");
            System.out.println("  Rate High (> 100,000): " + rateHigh + "%");
            
            return 0;
        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
            return 1;
        }
    }
}

@Command(name = "set-debit-rate", description = "Set debit account interest rate")
class SetDebitRate implements Callable<Integer> {
    @Parameters(index = "0", description = "Bank name")
    private String bankName;

    @Parameters(index = "1", description = "Interest rate (annual percentage)")
    private Double rate;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findBankByName(bankName);

            if (bank == null) {
                System.err.println("Error: Bank with name '" + bankName + "' not found");
                return 1;
            }

            bank.setDebitInterestRate(rate);
            
            System.out.println("Debit interest rate set successfully:");
            System.out.println("  Bank: " + bankName);
            System.out.println("  Rate: " + rate + "%");
            
            return 0;
        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
            return 1;
        }
    }
}

@Command(name = "set-credit-commission", description = "Set credit account commission")
class SetCreditCommission implements Callable<Integer> {
    @Parameters(index = "0", description = "Bank name")
    private String bankName;

    @Parameters(index = "1", description = "Commission amount (fixed sum)")
    private Double commission;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findBankByName(bankName);

            if (bank == null) {
                System.err.println("Error: Bank with name '" + bankName + "' not found");
                return 1;
            }

            bank.setCreditCommission(commission);
            
            System.out.println("Credit commission set successfully:");
            System.out.println("  Bank: " + bankName);
            System.out.println("  Commission: " + commission);
            
            return 0;
        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
            return 1;
        }
    }
}

@Command(name = "skip-time", description = "Skip time (days/months/years) and process interest/commission")
class SkipTime implements Callable<Integer> {
    @Parameters(index = "0", description = "Time unit (days|months|years)")
    private String unit;

    @Parameters(index = "1", description = "Amount of time units to skip")
    private Integer amount;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            String unitLower = unit.toLowerCase();
            
            switch (unitLower) {
                case "days":
                case "day":
                    centralBank.skipDays(amount);
                    System.out.println("Skipped " + amount + " day(s)");
                    break;
                case "months":
                case "month":
                    centralBank.skipMonths(amount);
                    System.out.println("Skipped " + amount + " month(s)");
                    break;
                case "years":
                case "year":
                    centralBank.skipYears(amount);
                    System.out.println("Skipped " + amount + " year(s)");
                    break;
                default:
                    System.err.println("Error: Invalid time unit. Use: days, months, or years");
                    return 1;
            }
            
            System.out.println("Current date: " + centralBank.getCurrentDate());
            System.out.println("Interest and commission have been processed");
            
            return 0;
        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
            return 1;
        }
    }
}

@Command(name = "subscribe", description = "Subscribe client to notifications about account changes")
class Subscribe implements Callable<Integer> {
    @Parameters(index = "0", description = "Bank name")
    private String bankName;

    @Parameters(index = "1", description = "Client ID")
    private String clientId;

    @Override
    public Integer call() throws Exception {
        try {
            CentralBank centralBank = CentralBank.getInstance();
            Bank bank = centralBank.findBankByName(bankName);

            if (bank == null) {
                System.err.println("Error: Bank with name '" + bankName + "' not found");
                return 1;
            }

            Client client = bank.findClientById(clientId);
            if (client == null) {
                System.err.println("Error: Client with ID '" + clientId + "' not found");
                return 1;
            }

            NotificationObserver observer = new ConsoleNotificationObserver(clientId);
            bank.subscribe(clientId, observer);
            
            System.out.println("Client subscribed to notifications:");
            System.out.println("  Client ID: " + clientId);
            System.out.println("  Bank: " + bankName);
            System.out.println("  Notification method: CONSOLE");
            
            return 0;
        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
            return 1;
        }
    }
}