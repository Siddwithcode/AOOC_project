package dao;

import model.Transaction;

import java.util.List;

public interface TransactionDao {
    void saveTransaction(Transaction transaction);

    List<Transaction> getTransactionsByUsername(String username);
}
