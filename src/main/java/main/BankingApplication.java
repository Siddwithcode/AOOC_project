package main;

import dao.MongoTransactionDao;
import dao.MongoUserDao;
import exception.AuthenticationException;
import exception.BankingException;
import model.Transaction;
import model.User;
import service.BankingService;
import service.BankingServiceImpl;
import util.AsyncFileLogger;

import java.util.List;
import java.util.Scanner;

public class BankingApplication {
    private final BankingService bankingService;
    private final Scanner scanner;

    public BankingApplication() {
        this.bankingService = new BankingServiceImpl(new MongoUserDao(), new MongoTransactionDao());
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        AsyncFileLogger.start();
        BankingApplication app = new BankingApplication();
        app.start();
    }

    private void start() {
        while (true) {
            System.out.println("\n===== Banking System =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            int choice = readInt();
            switch (choice) {
                case 1 -> register();
                case 2 -> login();
                case 3 -> {
                    System.out.println("Thank you for using Banking System.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void register() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            bankingService.register(username, password);
            User user = bankingService.login(username, password);
            System.out.println("Registration successful. Your account number: " + user.getAccount().getAccountNumber());
        } catch (BankingException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void login() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            User user = bankingService.login(username, password);
            System.out.println("Login successful. Welcome " + user.getUsername() + "!");
            userMenu(user.getUsername());
        } catch (AuthenticationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void userMenu(String username) {
        while (true) {
            System.out.println("\n===== User Menu =====");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Check Balance");
            System.out.println("5. Transaction History");
            System.out.println("6. Logout");
            System.out.print("Choose option: ");

            int choice = readInt();
            try {
                if (choice == 6) {
                    System.out.println("Logged out.");
                    return;
                }
                handleUserChoice(username, choice);
            } catch (BankingException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void handleUserChoice(String username, int choice) throws BankingException {
        switch (choice) {
            case 1 -> amountAction(username, "Enter deposit amount: ", true);
            case 2 -> amountAction(username, "Enter withdraw amount: ", false);
            case 3 -> {
                System.out.print("Enter destination account number: ");
                String accountNumber = scanner.nextLine();
                System.out.print("Enter transfer amount: ");
                double amount = readDouble();
                bankingService.transfer(username, accountNumber, amount);
                System.out.println("Transfer successful.");
            }
            case 4 -> System.out.println("Current balance: " + bankingService.checkBalance(username));
            case 5 -> {
                List<Transaction> list = bankingService.getTransactionHistory(username);
                if (list.isEmpty()) {
                    System.out.println("No transactions found.");
                    return;
                }
                System.out.println("\n--- Transactions ---");
                for (Transaction t : list) {
                    System.out.printf("%s | %s | Amount: %.2f | %s%n",
                            t.getTimestamp(), t.getType(), t.getAmount(), t.getNote());
                }
            }
            default -> System.out.println("Invalid option.");
        }
    }

    private void amountAction(String username, String prompt, boolean isDeposit) throws BankingException {
        System.out.print(prompt);
        double amount = readDouble();
        if (isDeposit) {
            bankingService.deposit(username, amount);
            System.out.println("Deposit successful.");
        } else {
            bankingService.withdraw(username, amount);
            System.out.println("Withdraw successful.");
        }
    }

    private int readInt() {
        while (true) {
            try {
                String input = scanner.nextLine();
                return Integer.parseInt(input.trim());
            } catch (Exception e) {
                System.out.print("Enter valid number: ");
            }
        }
    }

    private double readDouble() {
        while (true) {
            try {
                String input = scanner.nextLine();
                return Double.parseDouble(input.trim());
            } catch (Exception e) {
                System.out.print("Enter valid amount: ");
            }
        }
    }
}
