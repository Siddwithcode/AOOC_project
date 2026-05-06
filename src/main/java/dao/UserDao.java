package dao;

import model.User;

public interface UserDao {
    void saveUser(User user);

    User findByUsername(String username);

    User findByAccountNumber(String accountNumber);

    void updateBalance(String username, double newBalance);
}
