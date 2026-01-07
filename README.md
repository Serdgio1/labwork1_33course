# Banking System

A banking system application implementing SOLID principles, GRASP patterns, and GoF design patterns.

## Project Structure

```
src/main/java/com/labwork1/
├── Main.java                          # Application entry point
│
├── domain/                            # Domain entities
│   ├── Client.java                   # Client entity
│   ├── Bank.java                     # Bank entity
│   ├── Transaction.java              # Transaction entity
│   ├── IAccount.java                 # Account interface
│   ├── Account.java                  # Abstract account base class
│   ├── DebitAccount.java             # Debit account implementation
│   ├── DepositAccount.java           # Deposit account implementation
│   └── CreditAccount.java            # Credit account implementation
│
├── service/                           # Business logic services
│   ├── CentralBank.java             # Central bank (singleton)
│   └── TimeManager.java              # Virtual time management
│
├── factory/                           # Factory pattern implementation
│   ├── IAccountFactory.java          # Account factory interface
│   ├── AccountFactoryRegistry.java   # Factory registry
│   ├── AccountFactoryInitializer.java # Factory initialization
│   └── AccountCreationParams.java     # Account creation parameters
│
├── util/                              # Utility classes
│   ├── IdGenerator.java              # ID generation utility
│   └── DepositInterestRates.java     # Deposit interest rates configuration
│
├── notification/                      # Notification system (Observer Pattern)
│   ├── NotificationObserver.java     # Observer interface
│   └── ConsoleNotificationObserver.java # Console notification implementation
│
└── cli/                               # Command-line interface
    └── ConsoleApp.java                # Console application
```

## Design Patterns Used

- **Singleton**: `CentralBank`, `TimeManager`, `AccountFactoryRegistry`
- **Factory**: `IAccountFactory`, `AccountFactoryRegistry` (without switch statements)
- **Observer**: `NotificationObserver`, `ConsoleNotificationObserver`
- **Registry**: `AccountFactoryRegistry` for account type registration
- **Builder**: `AccountCreationParams` for flexible account creation

## SOLID Principles

- **Single Responsibility**: Each class has one clear responsibility
- **Open/Closed**: New account types can be added without modifying existing code
- **Liskov Substitution**: All account types implement `IAccount` interface
- **Interface Segregation**: Separate interfaces for different concerns
- **Dependency Inversion**: Code depends on abstractions (`IAccount`, `IAccountFactory`)

## Features

- Three account types: Debit, Deposit, Credit
- Step-by-step client creation
- Transaction history and cancellation
- Time acceleration mechanism
- Interest and commission calculation
- Notification system (Observer Pattern)
- Suspicious account handling
- Inter-bank transfers

## Building and Running

```bash
# Build the project
./gradlew build

# Run the application
./gradlew run

# Generate JavaDoc documentation
./gradlew javadoc
```

After generating JavaDoc, you can view it by opening:
```
build/docs/javadoc/index.html
```

## Usage Examples

```bash
> create-bank "First Bank"
> set-deposit-rates "First Bank" 3.0 3.5 4.0
> set-debit-rate "First Bank" 3.65
> set-credit-commission "First Bank" 50.0
> create-client John Doe -b "First Bank"
> create-account debit "First Bank" <clientId>
> deposit <accountId> 1000
> skip-time months 1
> subscribe "First Bank" <clientId>
```
