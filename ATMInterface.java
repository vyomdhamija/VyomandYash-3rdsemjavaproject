import java.io.*;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ============================================
// Transaction.java (Abstract Base Class - P5, P6)
// ============================================
abstract class Transaction {
    protected Account account;
    protected double amount;
    protected LocalDateTime timestamp;
    protected String transactionId;
    private static int idCounter = 1000;
    
    public Transaction(Account account, double amount) {
        this.account = account;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.transactionId = "TXN" + (idCounter++);
    }
    
    public abstract boolean execute();
    public abstract String getTransactionType();
    
    public String getTransactionDetails() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
        return String.format("[%s] %s | %s | Amount: $%.2f", 
            transactionId, 
            timestamp.format(formatter), 
            getTransactionType(), 
            amount);
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

// ============================================
// Deposit.java (P6 - Polymorphism)
// ============================================
class Deposit extends Transaction {
    private String depositType; // Cash, Check, Transfer
    
    public Deposit(Account account, double amount, String depositType) {
        super(account, amount);
        this.depositType = depositType;
    }
    
    @Override
    public boolean execute() {
        account.deposit(amount);
        return true;
    }
    
    @Override
    public String getTransactionType() {
        return "DEPOSIT (" + depositType + ")";
    }
}

// ============================================
// Withdrawal.java (P6 - Polymorphism)
// ============================================
class Withdrawal extends Transaction {
    private String withdrawalType; // ATM, Counter, Transfer
    
    public Withdrawal(Account account, double amount, String withdrawalType) {
        super(account, amount);
        this.withdrawalType = withdrawalType;
    }
    
    @Override
    public boolean execute() {
        return account.withdraw(amount);
    }
    
    @Override
    public String getTransactionType() {
        return "WITHDRAWAL (" + withdrawalType + ")";
    }
}

// ============================================
// BalanceInquiry.java (P6 - Polymorphism)
// ============================================
class BalanceInquiry extends Transaction {
    public BalanceInquiry(Account account) {
        super(account, 0.0);
    }
    
    @Override
    public boolean execute() {
        // Just a query, no balance change
        return true;
    }
    
    @Override
    public String getTransactionType() {
        return "BALANCE INQUIRY";
    }
}

// ============================================
// Transfer.java (P6 - Polymorphism) - NEW!
// ============================================
class Transfer extends Transaction {
    private String recipientAccount;
    
    public Transfer(Account account, double amount, String recipientAccount) {
        super(account, amount);
        this.recipientAccount = recipientAccount;
    }
    
    @Override
    public boolean execute() {
        return account.withdraw(amount);
    }
    
    @Override
    public String getTransactionType() {
        return "TRANSFER to " + recipientAccount;
    }
}

// ============================================
// Account.java (P4 - Encapsulation, P7 - Array)
// ============================================
class Account {
    private String accountNumber;
    private String accountHolderName;
    private String pin;
    private double balance;
    private double dailyWithdrawalLimit;
    private double dailyWithdrawnAmount;
    private Transaction[] transactionHistory; // P7: Array of Objects
    private int transactionCount;
    private boolean isLocked;
    private int failedLoginAttempts;
    
    public Account(String accountNumber, String accountHolderName, String pin, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.pin = pin;
        this.balance = initialBalance;
        this.dailyWithdrawalLimit = 1000.0;
        this.dailyWithdrawnAmount = 0.0;
        this.transactionHistory = new Transaction[200]; // P7: Array capacity
        this.transactionCount = 0;
        this.isLocked = false;
        this.failedLoginAttempts = 0;
    }
    
    // P4: Encapsulation - Private field access through methods
    public boolean validatePin(String enteredPin) {
        return this.pin.equals(enteredPin);
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public String getAccountHolderName() {
        return accountHolderName;
    }
    
    public double getBalance() {
        return balance;
    }
    
    public boolean isLocked() {
        return isLocked;
    }
    
    public void lockAccount() {
        this.isLocked = true;
    }
    
    public void unlockAccount() {
        this.isLocked = false;
        this.failedLoginAttempts = 0;
    }
    
    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 3) {
            lockAccount();
        }
    }
    
    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
    }
    
    public boolean changePin(String oldPin, String newPin) {
        if (validatePin(oldPin)) {
            this.pin = newPin;
            return true;
        }
        return false;
    }
    
    public void deposit(double amount) {
        this.balance += amount;
    }
    
    public boolean withdraw(double amount) {
        // Check daily limit
        if (dailyWithdrawnAmount + amount > dailyWithdrawalLimit) {
            return false;
        }
        if (amount > balance) {
            return false;
        }
        this.balance -= amount;
        this.dailyWithdrawnAmount += amount;
        return true;
    }
    
    public void resetDailyLimit() {
        this.dailyWithdrawnAmount = 0.0;
    }
    
    public double getRemainingDailyLimit() {
        return dailyWithdrawalLimit - dailyWithdrawnAmount;
    }
    
    public void addTransaction(Transaction transaction) {
        if (transactionCount < transactionHistory.length) {
            transactionHistory[transactionCount++] = transaction;
        } else {
            // Shift array to make room (remove oldest)
            for (int i = 0; i < transactionHistory.length - 1; i++) {
                transactionHistory[i] = transactionHistory[i + 1];
            }
            transactionHistory[transactionHistory.length - 1] = transaction;
        }
    }
    
    public Transaction[] getTransactionHistory() {
        Transaction[] history = new Transaction[transactionCount];
        for (int i = 0; i < transactionCount; i++) {
            history[i] = transactionHistory[i];
        }
        return history;
    }
    
    public int getTransactionCount() {
        return transactionCount;
    }
    
    public Transaction getLastTransaction() {
        if (transactionCount > 0) {
            return transactionHistory[transactionCount - 1];
        }
        return null;
    }
}

// ============================================
// Custom Exceptions (P3 - Exception Handling)
// ============================================
class InvalidPinException extends Exception {
    public InvalidPinException(String message) {
        super(message);
    }
}

class InsufficientFundsException extends Exception {
    private double availableBalance;
    private double requestedAmount;
    
    public InsufficientFundsException(String message, double availableBalance, double requestedAmount) {
        super(message);
        this.availableBalance = availableBalance;
        this.requestedAmount = requestedAmount;
    }
    
    public double getShortfall() {
        return requestedAmount - availableBalance;
    }
}

class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}

class AccountLockedException extends Exception {
    public AccountLockedException(String message) {
        super(message);
    }
}

class DailyLimitExceededException extends Exception {
    private double remainingLimit;
    
    public DailyLimitExceededException(String message, double remainingLimit) {
        super(message);
        this.remainingLimit = remainingLimit;
    }
    
    public double getRemainingLimit() {
        return remainingLimit;
    }
}

// ============================================
// AccountFileManager.java (P2 - File I/O)
// ============================================
class AccountFileManager {
    private static final String ACCOUNT_FILE = "account_data.txt";
    private static final String TRANSACTION_FILE = "transaction_history.txt";
    
    // P2: Save account data to file
    public static void saveAccount(Account account) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ACCOUNT_FILE))) {
            writer.println(account.getAccountNumber());
            writer.println(account.getAccountHolderName());
            writer.println(account.getBalance());
            writer.println(account.isLocked());
            writer.println(account.getRemainingDailyLimit());
            
            System.out.println("[System] Account data saved successfully.");
        } catch (IOException e) {
            System.out.println("[Error] Failed to save account data: " + e.getMessage());
        }
    }
    
    // P2: Save transaction history
    public static void saveTransactionHistory(Account account) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTION_FILE))) {
            Transaction[] history = account.getTransactionHistory();
            writer.println("=".repeat(80));
            writer.println("TRANSACTION HISTORY REPORT");
            writer.println("Account: " + account.getAccountNumber());
            writer.println("Account Holder: " + account.getAccountHolderName());
            writer.println("Total Transactions: " + history.length);
            writer.println("=".repeat(80));
            writer.println();
            
            for (int i = 0; i < history.length; i++) {
                writer.println((i + 1) + ". " + history[i].getTransactionDetails());
            }
            
            writer.println();
            writer.println("=".repeat(80));
            writer.println("End of Report");
            writer.println("=".repeat(80));
            
            System.out.println("[System] Transaction history exported to " + TRANSACTION_FILE);
        } catch (IOException e) {
            System.out.println("[Error] Failed to save transaction history: " + e.getMessage());
        }
    }
    
    // P2: Load account data from file
    public static double loadBalance() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ACCOUNT_FILE))) {
            reader.readLine(); // Skip account number
            reader.readLine(); // Skip account holder name
            String balanceLine = reader.readLine();
            if (balanceLine != null && !balanceLine.isEmpty()) {
                return Double.parseDouble(balanceLine);
            }
        } catch (FileNotFoundException e) {
            System.out.println("[Info] No previous account data found. Starting with default balance.");
        } catch (IOException e) {
            System.out.println("[Error] Error loading account data: " + e.getMessage());
        }
        return 5000.0; // Default balance
    }
}

// ============================================
// ATMInterface.java (P1, P8, P9)
// Main Application Class
// ============================================
public class ATMInterface {
    private Account account;
    private Scanner scanner;
    private static final int MAX_PIN_ATTEMPTS = 3;
    private boolean isAuthenticated;
    private int sessionTransactionCount;
    
    public ATMInterface() {
        scanner = new Scanner(System.in);
        double savedBalance = AccountFileManager.loadBalance();
        account = new Account("ACC-2024-1001", "John Doe", "1234", savedBalance);
        isAuthenticated = false;
        sessionTransactionCount = 0;
    }
    
    // P1: Console-based sequential interface with while loop
    public void start() {
        displayWelcomeBanner();
        
        try {
            authenticateUser();
            isAuthenticated = true;
            
            boolean running = true;
            while (running) { // P1: while loop for menu system
                displayMainMenu();
                int choice = getMenuChoice();
                
                // P9: Conditional statements for menu navigation
                switch (choice) {
                    case 1:
                        handleDeposit();
                        break;
                    case 2:
                        handleWithdrawal();
                        break;
                    case 3:
                        handleTransfer();
                        break;
                    case 4:
                        checkBalance();
                        break;
                    case 5:
                        viewMiniStatement();
                        break;
                    case 6:
                        viewDetailedStatement();
                        break;
                    case 7:
                        changePIN();
                        break;
                    case 8:
                        viewAccountInfo();
                        break;
                    case 9:
                        exportTransactionHistory();
                        break;
                    case 10:
                        running = false;
                        exitATM();
                        break;
                    default:
                        System.out.println("\n[Error] Invalid option. Please select 1-10.");
                        pauseScreen();
                }
            }
        } catch (InvalidPinException e) {
            displayError(e.getMessage());
            System.out.println("\n[Security] Access denied. ATM session terminated.");
        } catch (AccountLockedException e) {
            displayError(e.getMessage());
            System.out.println("\n[Security] Account locked. Please contact your bank.");
        }
    }
    
    private void displayWelcomeBanner() {
        clearScreen();
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + " ".repeat(78) + "║");
        System.out.println("║" + centerText("SECURE BANK ATM SYSTEM", 78) + "║");
        System.out.println("║" + centerText("Version 2.0", 78) + "║");
        System.out.println("║" + " ".repeat(78) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        System.out.println();
        System.out.println("  [Info] Your security is our priority");
        System.out.println("  [Info] All transactions are encrypted and logged");
        System.out.println();
    }
    
    // P3: Exception handling for authentication
    private void authenticateUser() throws InvalidPinException, AccountLockedException {
        System.out.println("┌" + "─".repeat(78) + "┐");
        System.out.println("│" + centerText("PIN AUTHENTICATION REQUIRED", 78) + "│");
        System.out.println("└" + "─".repeat(78) + "┘");
        System.out.println();
        
        // P9: Check if account is locked
        if (account.isLocked()) {
            throw new AccountLockedException("Account is locked due to multiple failed attempts.");
        }
        
        int attempts = 0;
        while (attempts < MAX_PIN_ATTEMPTS) {
            System.out.print("  Enter your 4-digit PIN: ");
            String enteredPin = scanner.nextLine();
            
            // P9: Conditional statement for PIN validation
            if (account.validatePin(enteredPin)) {
                account.resetFailedAttempts();
                System.out.println("\n  ✓ Authentication successful!");
                System.out.println("  ✓ Welcome, " + account.getAccountHolderName() + "!");
                pauseScreen();
                return;
            } else {
                attempts++;
                account.incrementFailedAttempts();
                
                // P9: Nested if-else for attempt tracking
                if (attempts < MAX_PIN_ATTEMPTS) {
                    System.out.println("\n  ✗ Invalid PIN entered.");
                    System.out.println("  ⚠ Attempts remaining: " + (MAX_PIN_ATTEMPTS - attempts));
                    System.out.println();
                } else {
                    account.lockAccount();
                }
            }
        }
        
        throw new InvalidPinException("Maximum PIN attempts exceeded. Account locked for security.");
    }
    
    private void displayMainMenu() {
        clearScreen();
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + centerText("MAIN MENU", 78) + "║");
        System.out.println("╠" + "═".repeat(78) + "╣");
        System.out.println("║  1. Deposit Money" + " ".repeat(59) + "║");
        System.out.println("║  2. Withdraw Cash" + " ".repeat(59) + "║");
        System.out.println("║  3. Transfer Funds" + " ".repeat(58) + "║");
        System.out.println("║  4. Check Balance" + " ".repeat(59) + "║");
        System.out.println("║  5. View Mini-Statement (Last 10 transactions)" + " ".repeat(29) + "║");
        System.out.println("║  6. View Detailed Statement (All transactions)" + " ".repeat(29) + "║");
        System.out.println("║  7. Change PIN" + " ".repeat(62) + "║");
        System.out.println("║  8. Account Information" + " ".repeat(53) + "║");
        System.out.println("║  9. Export Transaction History" + " ".repeat(45) + "║");
        System.out.println("║  10. Exit ATM" + " ".repeat(63) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        System.out.println();
        System.out.println("  Account: " + account.getAccountNumber() + " | Session Transactions: " + sessionTransactionCount);
        System.out.println();
        System.out.print("  Select option [1-10]: ");
    }
    
    private int getMenuChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    // P8: Objects as arguments, P3: Exception handling
    private void processTransaction(Account account, Transaction transaction, String description) {
        try {
            System.out.println("\n  [Processing] " + description + "...");
            Thread.sleep(500); // Simulate processing time
            
            if (transaction.execute()) {
                account.addTransaction(transaction);
                sessionTransactionCount++;
                System.out.println("  ✓ Transaction successful!");
                System.out.println("  ✓ Transaction ID: " + transaction.getTransactionId());
                
                // P2: Auto-save after each transaction
                AccountFileManager.saveAccount(account);
                return;
            }
            System.out.println("  ✗ Transaction failed!");
        } catch (InterruptedException e) {
            System.out.println("  ✗ Transaction interrupted!");
        }
    }
    
    // P3, P8, P9: Exception handling, objects as arguments, conditionals
    private void handleDeposit() {
        clearScreen();
        System.out.println("┌" + "─".repeat(78) + "┐");
        System.out.println("│" + centerText("DEPOSIT TRANSACTION", 78) + "│");
        System.out.println("└" + "─".repeat(78) + "┘");
        System.out.println();
        
        try {
            // Choose deposit type
            System.out.println("  Select deposit type:");
            System.out.println("  1. Cash Deposit");
            System.out.println("  2. Check Deposit");
            System.out.println("  3. Transfer Deposit");
            System.out.print("\n  Your choice: ");
            
            int typeChoice = Integer.parseInt(scanner.nextLine());
            String depositType = "";
            
            // P9: Conditional for deposit type selection
            if (typeChoice == 1) {
                depositType = "Cash";
            } else if (typeChoice == 2) {
                depositType = "Check";
            } else if (typeChoice == 3) {
                depositType = "Transfer";
            } else {
                throw new InvalidAmountException("Invalid deposit type selected.");
            }
            
            System.out.print("\n  Enter amount to deposit: $");
            double amount = Double.parseDouble(scanner.nextLine());
            
            // P9: Conditional validation
            if (amount <= 0) {
                throw new InvalidAmountException("Deposit amount must be positive.");
            }
            
            if (amount > 50000) {
                throw new InvalidAmountException("Single deposit cannot exceed $50,000.");
            }
            
            // P8: Pass account object as argument
            Deposit deposit = new Deposit(account, amount, depositType);
            processTransaction(account, deposit, "Processing " + depositType + " deposit");
            
            System.out.printf("\n  Previous Balance: $%,.2f\n", account.getBalance() - amount);
            System.out.printf("  Deposited Amount: $%,.2f\n", amount);
            System.out.printf("  New Balance: $%,.2f\n", account.getBalance());
            
            printReceipt(deposit);
            pauseScreen();
            
        } catch (NumberFormatException e) {
            displayError("Invalid amount format. Please enter numbers only.");
            pauseScreen();
        } catch (InvalidAmountException e) {
            displayError(e.getMessage());
            pauseScreen();
        }
    }
    
    // P3, P8, P9: Exception handling, objects as arguments, conditionals
    private void handleWithdrawal() {
        clearScreen();
        System.out.println("┌" + "─".repeat(78) + "┐");
        System.out.println("│" + centerText("WITHDRAWAL TRANSACTION", 78) + "│");
        System.out.println("└" + "─".repeat(78) + "┘");
        System.out.println();
        
        try {
            System.out.printf("  Current Balance: $%,.2f\n", account.getBalance());
            System.out.printf("  Daily Withdrawal Limit Remaining: $%,.2f\n", account.getRemainingDailyLimit());
            System.out.println();
            
            // Quick withdrawal options
            System.out.println("  Quick Withdrawal Options:");
            System.out.println("  1. $20    2. $50    3. $100   4. $200   5. Custom Amount");
            System.out.print("\n  Your choice: ");
            
            int choice = Integer.parseInt(scanner.nextLine());
            double amount = 0;
            
            // P9: Conditional for withdrawal amount selection
            if (choice == 1) {
                amount = 20;
            } else if (choice == 2) {
                amount = 50;
            } else if (choice == 3) {
                amount = 100;
            } else if (choice == 4) {
                amount = 200;
            } else if (choice == 5) {
                System.out.print("\n  Enter custom amount: $");
                amount = Double.parseDouble(scanner.nextLine());
            } else {
                throw new InvalidAmountException("Invalid option selected.");
            }
            
            // P9: Multiple conditional validations
            if (amount <= 0) {
                throw new InvalidAmountException("Withdrawal amount must be positive.");
            }
            
            if (amount % 20 != 0) {
                throw new InvalidAmountException("Amount must be in multiples of $20.");
            }
            
            if (amount > account.getBalance()) {
                throw new InsufficientFundsException(
                    "Insufficient funds for this withdrawal.",
                    account.getBalance(),
                    amount
                );
            }
            
            if (amount > account.getRemainingDailyLimit()) {
                throw new DailyLimitExceededException(
                    "Daily withdrawal limit exceeded.",
                    account.getRemainingDailyLimit()
                );
            }
            
            // P8: Pass account object as argument
            Withdrawal withdrawal = new Withdrawal(account, amount, "ATM");
            processTransaction(account, withdrawal, "Processing ATM withdrawal");
            
            System.out.printf("\n  Previous Balance: $%,.2f\n", account.getBalance() + amount);
            System.out.printf("  Withdrawn Amount: $%,.2f\n", amount);
            System.out.printf("  New Balance: $%,.2f\n", account.getBalance());
            System.out.printf("  Remaining Daily Limit: $%,.2f\n", account.getRemainingDailyLimit());
            
            printReceipt(withdrawal);
            pauseScreen();
            
        } catch (NumberFormatException e) {
            displayError("Invalid input format. Please enter numbers only.");
            pauseScreen();
        } catch (InvalidAmountException e) {
            displayError(e.getMessage());
            pauseScreen();
        } catch (InsufficientFundsException e) {
            displayError(e.getMessage());
            System.out.printf("\n  Available Balance: $%,.2f\n", account.getBalance());
            System.out.printf("  Requested Amount: $%,.2f\n", e.getShortfall() + account.getBalance());
            System.out.printf("  Shortfall: $%,.2f\n", e.getShortfall());
            pauseScreen();
        } catch (DailyLimitExceededException e) {
            displayError(e.getMessage());
            System.out.printf("\n  Remaining Daily Limit: $%,.2f\n", e.getRemainingLimit());
            pauseScreen();
        }
    }
    
    // NEW FEATURE: Transfer funds
    private void handleTransfer() {
        clearScreen();
        System.out.println("┌" + "─".repeat(78) + "┐");
        System.out.println("│" + centerText("FUND TRANSFER", 78) + "│");
        System.out.println("└" + "─".repeat(78) + "┘");
        System.out.println();
        
        try {
            System.out.print("  Enter recipient account number: ");
            String recipientAccount = scanner.nextLine();
            
            // P9: Conditional validation
            if (recipientAccount.isEmpty() || recipientAccount.length() < 5) {
                throw new InvalidAmountException("Invalid account number format.");
            }
            
            System.out.print("  Enter transfer amount: $");
            double amount = Double.parseDouble(scanner.nextLine());
            
            if (amount <= 0) {
                throw new InvalidAmountException("Transfer amount must be positive.");
            }
            
            if (amount > account.getBalance()) {
                throw new InsufficientFundsException(
                    "Insufficient funds for this transfer.",
                    account.getBalance(),
                    amount
                );
            }
            
            System.out.print("\n  Confirm transfer of $" + String.format("%.2f", amount) + 
                           " to " + recipientAccount + "? (yes/no): ");
            String confirm = scanner.nextLine();
            
            // P9: Conditional for confirmation
            if (confirm.equalsIgnoreCase("yes")) {
                Transfer transfer = new Transfer(account, amount, recipientAccount);
                processTransaction(account, transfer, "Processing fund transfer");
                
                System.out.printf("\n  Transfer Details:\n");
                System.out.printf("  From Account: %s\n", account.getAccountNumber());
                System.out.printf("  To Account: %s\n", recipientAccount);
                System.out.printf("  Amount Transferred: $%,.2f\n", amount);
                System.out.printf("  New Balance: $%,.2f\n", account.getBalance());
                
                printReceipt(transfer);
            } else {
                System.out.println("\n  ✗ Transfer cancelled by user.");
            }
            
            pauseScreen();
            
        } catch (NumberFormatException e) {
            displayError("Invalid amount format.");
            pauseScreen();
        } catch (InvalidAmountException | InsufficientFundsException e) {
            displayError(e.getMessage());
            pauseScreen();
        }
    }
    
    private void checkBalance() {
        clearScreen();
        System.out.println("┌" + "─".repeat(78) + "┐");
        System.out.println("│" + centerText("BALANCE INQUIRY", 78) + "│");
        System.out.println("└" + "─".repeat(78) + "┘");
        System.out.println();
        
        BalanceInquiry inquiry = new BalanceInquiry(account);
        inquiry.execute();
        account.addTransaction(inquiry);
        sessionTransactionCount++;
        
        System.out.println("  Account Number: " + account.getAccountNumber());
        System.out.println("  Account Holder: " + account.getAccountHolderName());
        System.out.println();
        System.out.printf("  ┌─────────────────────────────────────────┐\n");
        System.out.printf("  │  AVAILABLE BALANCE:  $%,17.2f  │\n", account.getBalance());
        System.out.printf("  └─────────────────────────────────────────┘\n");
        System.out.println();
        System.out.printf("  Daily Withdrawal Limit: $%,.2f\n", account.getRemainingDailyLimit());
        System.out.println("  Last Transaction: " + 
            (account.getLastTransaction() != null ? 
             account.getLastTransaction().getTransactionType() : "None"));
        
        pauseScreen();
    }
    
    // P7: Display array of transaction objects
    private void viewMiniStatement() {
        clearScreen();
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + centerText("MINI-STATEMENT (LAST 10 TRANSACTIONS)", 78) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        System.out.println();
        
        Transaction[] history = account.getTransactionHistory();
        
        // P9: Conditional to check if there are transactions
        if (history.length == 0) {
            System.out.println("  No transactions found for this account.");
        } else {
            System.out.println("  Account: " + account.getAccountNumber());
            System.out.println("  Holder: " + account.getAccountHolderName());
            System.out.println("  " + "─".repeat(76));
            System.out.println();
            
            // Display last 10 transactions
            int start = Math.max(0, history.length - 10);
            for (int i = start; i < history.length; i++) {
                System.out.println("  " + (i + 1) + ". " + history[i].getTransactionDetails());
            }
        }
        
        System.out.println();
        System.out.println("  " + "─".repeat(76));
        System.out.printf("  Current Balance: $%,.2f\n", account.getBalance());
        System.out.println("  " + "═".repeat(76));
        
        pauseScreen();
    }
    
    // P7: Display full array of transaction objects
    private void viewDetailedStatement() {
        clearScreen();
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + centerText("DETAILED STATEMENT (ALL TRANSACTIONS)", 78) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        System.out.println();
        
        Transaction[] history = account.getTransactionHistory();
        
        // P9: Conditional check
        if (history.length == 0) {
            System.out.println("  No transactions found for this account.");
        } else {
            System.out.println("  Account Number: " + account.getAccountNumber());
            System.out.println("  Account Holder: " + account.getAccountHolderName());
            System.out.println("  Total Transactions: " + history.length);
            System.out.println("  " + "─".repeat(76));
            System.out.println();
            
            double runningBalance = 0;
            
            // P7: Iterate through entire array
            for (int i = 0; i < history.length; i++) {
                System.out.println("  " + (i + 1) + ". " + history[i].getTransactionDetails());
                
                // Show page break every 15 transactions
                if ((i + 1) % 15 == 0 && i < history.length - 1) {
                    System.out.println("\n  " + "─".repeat(76));
                    System.out.print("  Press Enter to view more transactions...");
                    scanner.nextLine();
                    System.out.println();
                }
            }
        }
        
        System.out.println();
        System.out.println("  " + "─".repeat(76));
        System.out.printf("  Current Balance: $%,.2f\n", account.getBalance());
        System.out.println("  " + "═".repeat(76));
        
        pauseScreen();
    }
    
    // NEW FEATURE: Change PIN
    private void changePIN() {
        clearScreen();
        System.out.println("┌" + "─".repeat(78) + "┐");
        System.out.println("│" + centerText("CHANGE PIN", 78) + "│");
        System.out.println("└" + "─".repeat(78) + "┘");
        System.out.println();
        
        try {
            System.out.print("  Enter current PIN: ");
            String oldPin = scanner.nextLine();
            
            System.out.print("  Enter new PIN (4 digits): ");
            String newPin = scanner.nextLine();
            
            System.out.print("  Confirm new PIN: ");
            String confirmPin = scanner.nextLine();
            
            // P9: Multiple conditional validations
            if (!newPin.equals(confirmPin)) {
                throw new InvalidPinException("PIN confirmation does not match.");
            }
            
            if (newPin.length() != 4) {
                throw new InvalidPinException("PIN must be exactly 4 digits.");
            }
            
            if (!newPin.matches("\\d+")) {
                throw new InvalidPinException("PIN must contain only digits.");
            }
            
            if (newPin.equals(oldPin)) {
                throw new InvalidPinException("New PIN must be different from current PIN.");
            }
            
            // P8: Pass account object and validate
            if (account.changePin(oldPin, newPin)) {
                System.out.println("\n  ✓ PIN changed successfully!");
                System.out.println("  ✓ Please remember your new PIN.");
                
                // P2: Save after PIN change
                AccountFileManager.saveAccount(account);
            } else {
                throw new InvalidPinException("Current PIN is incorrect.");
            }
            
            pauseScreen();
            
        } catch (InvalidPinException e) {
            displayError(e.getMessage());
            pauseScreen();
        }
    }
    
    // NEW FEATURE: View account information
    private void viewAccountInfo() {
        clearScreen();
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + centerText("ACCOUNT INFORMATION", 78) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        System.out.println();
        
        System.out.println("  ┌────────────────────────────────────────────────────────────────────────┐");
        System.out.println("  │  ACCOUNT DETAILS                                                       │");
        System.out.println("  ├────────────────────────────────────────────────────────────────────────┤");
        System.out.printf("  │  Account Number:        %-45s  │\n", account.getAccountNumber());
        System.out.printf("  │  Account Holder:        %-45s  │\n", account.getAccountHolderName());
        System.out.printf("  │  Account Status:        %-45s  │\n", 
            account.isLocked() ? "LOCKED" : "ACTIVE");
        System.out.printf("  │  Current Balance:       $%-44,.2f  │\n", account.getBalance());
        System.out.printf("  │  Daily Limit Remaining: $%-44,.2f  │\n", 
            account.getRemainingDailyLimit());
        System.out.printf("  │  Total Transactions:    %-45d  │\n", 
            account.getTransactionCount());
        System.out.printf("  │  Session Transactions:  %-45d  │\n", sessionTransactionCount);
        System.out.println("  └────────────────────────────────────────────────────────────────────────┘");
        System.out.println();
        
        if (account.getLastTransaction() != null) {
            System.out.println("  LAST TRANSACTION:");
            System.out.println("  " + account.getLastTransaction().getTransactionDetails());
        }
        
        pauseScreen();
    }
    
    // NEW FEATURE: Export transaction history to file
    private void exportTransactionHistory() {
        clearScreen();
        System.out.println("┌" + "─".repeat(78) + "┐");
        System.out.println("│" + centerText("EXPORT TRANSACTION HISTORY", 78) + "│");
        System.out.println("└" + "─".repeat(78) + "┘");
        System.out.println();
        
        Transaction[] history = account.getTransactionHistory();
        
        // P9: Conditional check
        if (history.length == 0) {
            System.out.println("  ✗ No transactions to export.");
        } else {
            System.out.println("  Exporting transaction history...");
            
            // P2: Save to file
            AccountFileManager.saveTransactionHistory(account);
            
            System.out.println("\n  ✓ Transaction history exported successfully!");
            System.out.println("  ✓ File saved as: transaction_history.txt");
            System.out.println("  ✓ Total transactions exported: " + history.length);
        }
        
        pauseScreen();
    }
    
    // Helper method to print receipt
    private void printReceipt(Transaction transaction) {
        System.out.println("\n  ┌────────────────────────────────────────────────────────────────────────┐");
        System.out.println("  │                          TRANSACTION RECEIPT                           │");
        System.out.println("  ├────────────────────────────────────────────────────────────────────────┤");
        System.out.printf("  │  Transaction ID:  %-53s  │\n", transaction.getTransactionId());
        System.out.printf("  │  Date/Time:       %-53s  │\n", 
            transaction.getTimestamp().format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss")));
        System.out.printf("  │  Type:            %-53s  │\n", transaction.getTransactionType());
        System.out.printf("  │  Account:         %-53s  │\n", account.getAccountNumber());
        System.out.printf("  │  Current Balance: $%-52,.2f  │\n", account.getBalance());
        System.out.println("  └────────────────────────────────────────────────────────────────────────┘");
    }
    
    private void exitATM() {
        clearScreen();
        
        // P2: Save all data before exit
        AccountFileManager.saveAccount(account);
        
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + centerText("THANK YOU", 78) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        System.out.println();
        System.out.println("  ✓ All account data has been saved securely");
        System.out.println("  ✓ Session completed successfully");
        System.out.println();
        System.out.println("  SESSION SUMMARY:");
        System.out.println("  ────────────────────────────────────────");
        System.out.println("  Account: " + account.getAccountNumber());
        System.out.println("  Transactions performed: " + sessionTransactionCount);
        System.out.printf("  Final Balance: $%,.2f\n", account.getBalance());
        System.out.println("  ────────────────────────────────────────");
        System.out.println();
        System.out.println("  Please take your card and any cash dispensed.");
        System.out.println("  Have a great day!");
        System.out.println();
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + centerText("Secure Bank - Your Trust, Our Priority", 78) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        
        scanner.close();
    }
    
    // Utility Methods
    private void clearScreen() {
        // Print multiple newlines to simulate screen clear
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }
    
    private String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < padding; i++) {
            sb.append(" ");
        }
        sb.append(text);
        while (sb.length() < width) {
            sb.append(" ");
        }
        return sb.toString();
    }
    
    private void pauseScreen() {
        System.out.println("\n  Press Enter to continue...");
        scanner.nextLine();
    }
    
    private void displayError(String message) {
        System.out.println("\n  ╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                          ERROR                                ║");
        System.out.println("  ╚═══════════════════════════════════════════════════════════════╝");
        System.out.println("  ✗ " + message);
    }
    
    // Main method - Entry point
    public static void main(String[] args) {
        ATMInterface atm = new ATMInterface();
        atm.start();
    }
}