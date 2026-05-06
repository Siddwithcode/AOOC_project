package service;

import exception.AuthenticationException;
import exception.BankingException;
import model.Transaction;
import model.User;

import java.util.List;

public interface BankingService {
    void register(String username, String password) throws BankingException;

    User login(String username, String password) throws AuthenticationException;

    void deposit(String username, double amount) throws BankingException;

    void withdraw(String username, double amount) throws BankingException;

    void transfer(String fromUsername, String toAccountNumber, double amount) throws BankingException;

    double checkBalance(String username) throws BankingException;

    List<Transaction> getTransactionHistory(String username) throws BankingException;
}
