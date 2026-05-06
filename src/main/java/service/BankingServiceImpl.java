package service;

import dao.TransactionDao;
import dao.UserDao;
import exception.AuthenticationException;
import exception.BankingException;
import exception.InsufficientBalanceException;
import exception.UserAlreadyExistsException;
import model.SavingsAccount;
import model.Transaction;
import model.TransactionType;
import model.User;
import util.AsyncFileLogger;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BankingServiceImpl implements BankingService {
    private final UserDao userDao;
    private final TransactionDao transactionDao;

    public BankingServiceImpl(UserDao userDao, TransactionDao transactionDao) {
        this.userDao = userDao;
        this.transactionDao = transactionDao;
    }

    @Override
    public void register(String username, String password) throws BankingException {
        if (blank(username) || blank(password)) throw new BankingException("Username/Password cannot be empty.");
        if (userDao.findByUsername(username) != null) {
            throw new UserAlreadyExistsException("Username already exists.");
        }
        String accountNumber = "ACC" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        userDao.saveUser(new User(username, password, new SavingsAccount(accountNumber, 0.0)));
    }

    @Override
    public User login(String username, String password) throws AuthenticationException {
        User user = userDao.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            throw new AuthenticationException("Invalid username or password.");
        }
        return user;
    }

    @Override
    public void deposit(String username, double amount) throws BankingException {
        if (amount <= 0) throw new BankingException("Amount must be greater than zero.");
        User user = requireUser(username);
        userDao.updateBalance(username, user.getAccount().getBalance() + amount);
        record(tx(user, TransactionType.DEPOSIT, amount, "Cash deposit"));
    }

    @Override
    public void withdraw(String username, double amount) throws BankingException {
        if (amount <= 0) throw new BankingException("Amount must be greater than zero.");
        User user = requireUser(username);
        double balance = user.getAccount().getBalance();
        if (balance < amount) {
            throw new InsufficientBalanceException("Insufficient balance.");
        }
        userDao.updateBalance(username, balance - amount);
        record(tx(user, TransactionType.WITHDRAW, amount, "Cash withdrawal"));
    }

    @Override
    public void transfer(String fromUsername, String toAccountNumber, double amount) throws BankingException {
        if (amount <= 0) throw new BankingException("Amount must be greater than zero.");
        User sender = requireUser(fromUsername);
        User receiver = userDao.findByAccountNumber(toAccountNumber);
        if (receiver == null) {
            throw new BankingException("Destination account not found.");
        }
        if (sender.getAccount().getAccountNumber().equals(toAccountNumber)) {
            throw new BankingException("Cannot transfer to same account.");
        }
        double senderBalance = sender.getAccount().getBalance();
        if (senderBalance < amount) {
            throw new InsufficientBalanceException("Insufficient balance for transfer.");
        }
        userDao.updateBalance(sender.getUsername(), senderBalance - amount);
        userDao.updateBalance(receiver.getUsername(), receiver.getAccount().getBalance() + amount);
        record(tx(sender, TransactionType.TRANSFER, amount, "Transferred to " + toAccountNumber));
        record(tx(receiver, TransactionType.TRANSFER, amount, "Received from " + sender.getAccount().getAccountNumber()));
    }

    @Override
    public double checkBalance(String username) throws BankingException {
        return requireUser(username).getAccount().getBalance();
    }

    @Override
    public List<Transaction> getTransactionHistory(String username) throws BankingException {
        requireUser(username);
        return transactionDao.getTransactionsByUsername(username);
    }

    private User requireUser(String username) throws BankingException {
        User user = userDao.findByUsername(username);
        if (user == null) {
            throw new BankingException("User not found.");
        }
        return user;
    }

    private void record(Transaction transaction) {
        transactionDao.saveTransaction(transaction);
        AsyncFileLogger.log(transaction.getUsername() + " | " + transaction.getType() + " | " + transaction.getAmount() + " | " + transaction.getNote());
    }

    private Transaction tx(User user, TransactionType type, double amount, String note) {
        return new Transaction(user.getUsername(), user.getAccount().getAccountNumber(), type, amount, LocalDateTime.now(), note);
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
