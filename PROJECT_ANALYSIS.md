# 🏦 Banking Application - OOPS Project Analysis

## Project Overview
This is a **Java Banking System** with both console-based and GUI (Swing) implementations. It uses MongoDB for database operations and demonstrates advanced OOPS concepts.

---

## 📋 1. CLASSES & OBJECTS

### What is a Class?
A **class** is a blueprint for creating objects. It defines the properties (variables) and behaviors (methods) that objects will have.

### What is an Object?
An **object** is an instance of a class - a real implementation created in memory based on the class blueprint.

---

### 1.1 Model Classes (User, Account, Transaction)

#### **File: `src/main/java/model/User.java`**
```java
public class User {
    private String username;      // Property/Attribute
    private String password;      // Property/Attribute
    private Account account;      // Property/Attribute - HAS-A relationship

    public User(String username, String password, Account account) {  // Constructor
        this.username = username;
        this.password = password;
        this.account = account;
    }
}
```

**Why used here?**
- Represents a real-world entity (Bank User)
- Encapsulates user data
- Single object holds all user-related information

**How object is created in `BankingServiceImpl.java` (Line 36):**
```java
userDao.saveUser(new User(username, password, new SavingsAccount(accountNumber, 0.0)));
// Here: new User(...) creates an object
```

---

#### **File: `src/main/java/model/Account.java`**
```java
public abstract class Account {      // Abstract class
    private final String accountNumber;
    private double balance;

    protected Account(String accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public abstract String getAccountType();  // Abstract method
}
```

**Why used here?**
- Represents account as a concept that all accounts share
- Defines common properties (accountNumber, balance)
- Forces subclasses to implement `getAccountType()`

---

#### **File: `src/main/java/model/Transaction.java`**
```java
public class Transaction {
    private String username;
    private String accountNumber;
    private TransactionType type;
    private double amount;
    private LocalDateTime timestamp;
    private String note;

    public Transaction(String username, String accountNumber, TransactionType type, 
                      double amount, LocalDateTime timestamp, String note) {
        // Constructor initializes all properties
        this.username = username;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.note = note;
    }
}
```

**Why used here?**
- Captures a single transaction event
- Stores transaction history data
- Created in `BankingServiceImpl.java` line 90: `new Transaction(...)`

---

### 1.2 Service Classes

#### **File: `src/main/java/service/BankingServiceImpl.java`**
```java
public class BankingServiceImpl implements BankingService {
    private final UserDao userDao;           // Composition: "HAS-A"
    private final TransactionDao transactionDao;  // Composition: "HAS-A"

    public BankingServiceImpl(UserDao userDao, TransactionDao transactionDao) {
        this.userDao = userDao;
        this.transactionDao = transactionDao;
    }
}
```

**Why used here?**
- Single object to manage all banking operations
- Contains references to DAO objects (composition)
- Used in `BankingApplication.java` line 21

---

#### **File: `src/main/java/main/BankingApplication.java`**
```java
public class BankingApplication {
    private final BankingService bankingService;  // HAS-A relationship
    private final Scanner scanner;                // HAS-A relationship

    public BankingApplication() {
        this.bankingService = new BankingServiceImpl(
            new MongoUserDao(),
            new MongoTransactionDao()
        );
        this.scanner = new Scanner(System.in);
    }
}
```

**Why used here?**
- Main application object
- Orchestrates user interactions
- Created in `main()` method: `new BankingApplication()`

---

### 1.3 DAO Classes

#### **File: `src/main/java/dao/MongoUserDao.java`**
```java
public class MongoUserDao implements UserDao {
    private final MongoCollection<Document> usersCollection;

    public MongoUserDao() {
        MongoDatabase database = MongoConnection.getDatabase();
        this.usersCollection = database.getCollection(
            ConfigLoader.get("mongo.users.collection")
        );
    }
}
```

**Why used here?**
- Encapsulates database operations for User
- Contains MongoDB connection logic
- Responsible for mapping database documents to User objects

---

### 1.4 GUI Classes (Swing Components)

#### **File: `src/main/java/gui/LoginFrame.java`**
```java
public class LoginFrame extends JFrame {
    private BankingService service;

    class GradientPanel extends JPanel {  // Inner class (object within object)
        @Override
        protected void paintComponent(Graphics g) {
            // Custom drawing logic
        }
    }

    public LoginFrame() {
        service = new BankingServiceImpl(
            new MongoUserDao(),
            new MongoTransactionDao()
        );
        
        JLabel title = new JLabel("DYP Bank");
        JTextField usernameField = new JTextField();
        JButton loginBtn = new JButton("Login");
        // Each component is an object
    }
}
```

**Why used here?**
- Each GUI element is an object: JFrame, JPanel, JLabel, JButton, JTextField
- `GradientPanel` is an inner class object that extends JPanel
- Demonstrates composition of GUI components

---

## 🔄 2. INHERITANCE

### What is Inheritance?
**Inheritance** allows a class to acquire properties and methods from a parent class. The child class "extends" or "implements" the parent, creating an "IS-A" relationship.

### Types in Java:
1. **Class-to-Class**: `public class SavingsAccount extends Account {}`
2. **Class-to-Interface**: `public class MongoUserDao implements UserDao {}`

---

### 2.1 Abstract Class Inheritance

#### **File: `src/main/java/model/Account.java`** (Parent/Abstract Class)
```java
public abstract class Account {          // Parent class
    private final String accountNumber;
    private double balance;

    protected Account(String accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public abstract String getAccountType();
}
```

#### **File: `src/main/java/model/SavingsAccount.java`** (Child/Concrete Class)
```java
public class SavingsAccount extends Account {  // IS-A relationship
    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, balance);  // Call parent constructor
    }

    @Override
    public String getAccountType() {    // Implement abstract method
        return "SAVINGS";
    }
}
```

**Why used here?**
- Different account types may have different behaviors in future
- SavingsAccount "IS-A" Account
- Child class inherits: `getAccountNumber()`, `getBalance()`, `setBalance()`
- Child class overrides: `getAccountType()`

**Where used:**
- `BankingServiceImpl.java` line 36: `new SavingsAccount(accountNumber, 0.0)`
- `MongoUserDao.java` line 50: `new SavingsAccount(accountNumber, balance)`

---

### 2.2 Exception Class Inheritance

#### **File: `src/main/java/exception/BankingException.java`** (Parent)
```java
public class BankingException extends Exception {
    public BankingException(String message) {
        super(message);
    }
}
```

#### **File: `src/main/java/exception/AuthenticationException.java`** (Child)
```java
public class AuthenticationException extends BankingException {
    public AuthenticationException(String message) {
        super(message);
    }
}
```

#### **File: `src/main/java/exception/InsufficientBalanceException.java`** (Child)
```java
public class InsufficientBalanceException extends BankingException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
```

**Why used here?**
- **Exception hierarchy**: All banking exceptions inherit from `BankingException`
- Allows catching specific exceptions or general `BankingException`
- Clear exception handling in `BankingServiceImpl.java`:

```java
@Override
public User login(String username, String password) throws AuthenticationException {
    User user = userDao.findByUsername(username);
    if (user == null || !user.getPassword().equals(password)) {
        throw new AuthenticationException("Invalid username or password.");  // Line 44
    }
    return user;
}
```

**Advantages:**
- Can catch by parent type: `catch(BankingException e) { }`
- Can catch by specific type: `catch(InsufficientBalanceException e) { }`

---

### 2.3 GUI Class Inheritance

#### **File: `src/main/java/gui/LoginFrame.java`**
```java
public class LoginFrame extends JFrame {    // Inherits from Swing's JFrame
    class GradientPanel extends JPanel {    // Inner class inherits from JPanel
        @Override
        protected void paintComponent(Graphics g) {
            // Override parent method to draw custom gradient
            super.paintComponent(g);        // Call parent implementation
            Graphics2D g2d = (Graphics2D) g;
            // Custom drawing...
        }
    }
}
```

**Why used here?**
- `LoginFrame` IS-A `JFrame` (Swing window)
- `GradientPanel` IS-A `JPanel` (Swing panel)
- Inherits all GUI capabilities from parent classes
- Overrides `paintComponent()` to create custom gradient effect

---

## 🔌 3. INTERFACES

### What is an Interface?
An **interface** is a contract that defines what methods a class must implement. It enforces a common behavior across different classes. (100% abstraction)

---

### 3.1 DAO Interfaces (Data Access Pattern)

#### **File: `src/main/java/dao/UserDao.java`** (Interface)
```java
public interface UserDao {
    void saveUser(User user);
    User findByUsername(String username);
    User findByAccountNumber(String accountNumber);
    void updateBalance(String username, double newBalance);
}
```

**Why used here?**
- Defines contract for all User database operations
- Multiple implementations possible (MongoDB, MySQL, etc.)
- Loose coupling between service and database

#### **File: `src/main/java/dao/MongoUserDao.java`** (Implementation)
```java
public class MongoUserDao implements UserDao {
    @Override
    public void saveUser(User user) { /* MongoDB logic */ }
    
    @Override
    public User findByUsername(String username) { /* MongoDB logic */ }
    
    @Override
    public User findByAccountNumber(String accountNumber) { /* MongoDB logic */ }
    
    @Override
    public void updateBalance(String username, double newBalance) { /* MongoDB logic */ }
}
```

**Benefit:**
- If we want to switch to MySQL, create `MySQLUserDao implements UserDao`
- Rest of the code doesn't need changes!

---

### 3.2 Service Interface

#### **File: `src/main/java/service/BankingService.java`** (Interface)
```java
public interface BankingService {
    void register(String username, String password) throws BankingException;
    User login(String username, String password) throws AuthenticationException;
    void deposit(String username, double amount) throws BankingException;
    void withdraw(String username, double amount) throws BankingException;
    void transfer(String fromUsername, String toAccountNumber, double amount) throws BankingException;
    double checkBalance(String username) throws BankingException;
    List<Transaction> getTransactionHistory(String username) throws BankingException;
}
```

#### **File: `src/main/java/service/BankingServiceImpl.java`** (Implementation)
```java
public class BankingServiceImpl implements BankingService {
    // Implements all methods defined in interface
    @Override
    public void register(String username, String password) throws BankingException { /* logic */ }
    
    @Override
    public void deposit(String username, double amount) throws BankingException { /* logic */ }
    // ... other implementations
}
```

**Why used here?**
- Defines banking operations contract
- Easy to test (can mock the interface)
- Easy to extend with new implementations

---

### 3.3 How Interfaces are Used in Application

**In `BankingApplication.java`:**
```java
private final BankingService bankingService;  // Reference to interface

public BankingApplication() {
    // Can use any implementation
    this.bankingService = new BankingServiceImpl(
        new MongoUserDao(),           // Passes interface reference
        new MongoTransactionDao()
    );
}
```

**In `BankingServiceImpl.java`:**
```java
public class BankingServiceImpl implements BankingService {
    private final UserDao userDao;              // Interface reference
    private final TransactionDao transactionDao;  // Interface reference

    public BankingServiceImpl(UserDao userDao, TransactionDao transactionDao) {
        this.userDao = userDao;
        this.transactionDao = transactionDao;
    }
}
```

**Advantage:**
- Can switch implementation without changing code that uses it

---

## ⚠️ 4. EXCEPTION HANDLING

### What is Exception Handling?
Exception handling manages errors gracefully instead of crashing the program. Uses `try-catch-finally` blocks.

---

### 4.1 Custom Exception Hierarchy

#### **Parent Exception: `BankingException.java`**
```java
public class BankingException extends Exception {
    public BankingException(String message) {
        super(message);
    }
}
```

#### **Child Exceptions:**
- `AuthenticationException` - Wrong login credentials
- `InsufficientBalanceException` - Not enough money
- `UserAlreadyExistsException` - Duplicate username

---

### 4.2 Throwing Exceptions

#### **File: `src/main/java/service/BankingServiceImpl.java`**

**Register method (Line 29):**
```java
@Override
public void register(String username, String password) throws BankingException {
    if (blank(username) || blank(password)) 
        throw new BankingException("Username/Password cannot be empty.");
    
    if (userDao.findByUsername(username) != null) {
        throw new UserAlreadyExistsException("Username already exists.");
    }
    // ... create user
}
```

**Login method (Line 42):**
```java
@Override
public User login(String username, String password) throws AuthenticationException {
    User user = userDao.findByUsername(username);
    if (user == null || !user.getPassword().equals(password)) {
        throw new AuthenticationException("Invalid username or password.");
    }
    return user;
}
```

**Withdraw method (Line 60):**
```java
@Override
public void withdraw(String username, double amount) throws BankingException {
    if (amount <= 0) 
        throw new BankingException("Amount must be greater than zero.");
    
    User user = requireUser(username);
    double balance = user.getAccount().getBalance();
    if (balance < amount) {
        throw new InsufficientBalanceException("Insufficient balance.");
    }
    // ... perform withdrawal
}
```

---

### 4.3 Catching Exceptions

#### **File: `src/main/java/main/BankingApplication.java`**
```java
private void login() {
    // ... get username and password ...
    try {
        User user = bankingService.login(username, password);
        openUserDashboard(user);
    } catch (AuthenticationException e) {
        System.out.println("❌ " + e.getMessage());
    }
}

private void register() {
    // ... get username and password ...
    try {
        bankingService.register(username, password);
        System.out.println("✅ Registration successful!");
    } catch (UserAlreadyExistsException e) {
        System.out.println("❌ " + e.getMessage());
    } catch (BankingException e) {
        System.out.println("❌ " + e.getMessage());
    }
}

private void deposit() {
    // ... get amount ...
    try {
        bankingService.deposit(username, amount);
        System.out.println("✅ Deposit successful!");
    } catch (BankingException e) {
        System.out.println("❌ " + e.getMessage());
    }
}
```

**Why used here?**
- Prevents program crash on errors
- Provides user-friendly error messages
- Different handling for different exceptions

---

## 💾 5. FILE I/O

### What is File I/O?
File I/O (Input/Output) involves reading from and writing to files on disk.

---

### 5.1 Configuration File Reading

#### **File: `src/main/java/util/ConfigLoader.java`**
```java
public class ConfigLoader {
    private static final Map<String, String> CONFIG = new HashMap<>();

    static {
        try (InputStream input = ConfigLoader.class
            .getClassLoader()
            .getResourceAsStream("config.properties")) {
            
            Properties prop = new Properties();
            prop.load(input);  // Read from config.properties
            
            prop.forEach((key, value) -> 
                CONFIG.put((String) key, (String) value)
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config", e);
        }
    }

    public static String get(String key) {
        return CONFIG.get(key);
    }
}
```

**What is `config.properties`?**
```properties
mongo.uri=mongodb://localhost:27017
mongo.database=banking_system
mongo.users.collection=users
mongo.transactions.collection=transactions
transaction.log.file=logs/transactions.log
```

**Why used here?**
- Separates configuration from code
- Easy to change settings without recompiling

---

### 5.2 Transaction Logging (Writing to File)

#### **File: `src/main/java/util/AsyncFileLogger.java`**
```java
public final class AsyncFileLogger {
    private static final BlockingQueue<String> LOG_QUEUE = new LinkedBlockingQueue<>();

    public static void start() {
        Thread worker = new Thread(() -> {
            while (true) {
                try {
                    String line = LOG_QUEUE.take();      // Get message
                    appendToFile(line);                  // Write to file
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "transaction-file-logger");
        
        worker.setDaemon(true);
        worker.start();
    }

    public static void log(String message) {
        String line = LocalDateTime.now() + " | " + message;
        LOG_QUEUE.offer(line);  // Add to queue
    }

    private static void appendToFile(String line) throws IOException {
        String filePath = ConfigLoader.get("transaction.log.file");
        // try-with-resources: automatically closes file
        try (BufferedWriter writer = new BufferedWriter(
            new FileWriter(filePath, true))) {  // append mode
            writer.write(line);
            writer.newLine();
        }
    }
}
```

**Why used here?**
- Logs all transactions to file for audit trail
- Asynchronous: doesn't block user operations
- File is opened and closed properly (try-with-resources)

**File structure:**
```
logs/transactions.log
2025-05-06T10:30:45.123 | john_doe | DEPOSIT | 5000.0 | Cash deposit
2025-05-06T10:35:22.456 | john_doe | TRANSFER | 1000.0 | Transferred to ACC12345678
2025-05-06T10:40:10.789 | jane_smith | WITHDRAW | 500.0 | Cash withdrawal
```

**Usage in `BankingServiceImpl.java` (Line 92):**
```java
private void record(Transaction transaction) {
    transactionDao.saveTransaction(transaction);  // Save to MongoDB
    AsyncFileLogger.log(transaction.getUsername() + " | " 
        + transaction.getType() + " | " 
        + transaction.getAmount() + " | " 
        + transaction.getNote());  // Save to file
}
```

---

## 📦 6. PACKAGES

### What are Packages?
**Packages** organize classes into namespaces, preventing name conflicts and organizing code logically.

---

### 6.1 Package Structure

```
src/main/java/
├── main/                      # Main application package
│   ├── BankingApplication.java
│   └── AppLauncher.java
│
├── model/                     # Data model package
│   ├── User.java
│   ├── Account.java
│   ├── SavingsAccount.java
│   ├── Transaction.java
│   └── TransactionType.java
│
├── dao/                       # Data access layer package
│   ├── UserDao.java          (Interface)
│   ├── MongoUserDao.java     (Implementation)
│   ├── TransactionDao.java   (Interface)
│   └── MongoTransactionDao.java (Implementation)
│
├── service/                   # Business logic package
│   ├── BankingService.java   (Interface)
│   └── BankingServiceImpl.java (Implementation)
│
├── gui/                       # Graphical user interface package
│   ├── LoginFrame.java
│   ├── DashboardFrame.java
│   ├── DepositFrame.java
│   ├── WithdrawFrame.java
│   ├── TransferFrame.java
│   ├── BalanceFrame.java
│   ├── HistoryFrame.java
│   ├── ProfileFrame.java
│   └── RegisterFrame.java
│
├── exception/                 # Custom exceptions package
│   ├── BankingException.java
│   ├── AuthenticationException.java
│   ├── InsufficientBalanceException.java
│   └── UserAlreadyExistsException.java
│
└── util/                      # Utility classes package
    ├── AsyncFileLogger.java
    ├── ConfigLoader.java
    └── MongoConnection.java
```

### 6.2 Why Use Packages?

**Prevents name conflicts:**
```java
// Two different classes can have same name
gui.LoginFrame          // GUI package
security.LoginFrame     // Security package
```

**Organize by concern:**
- **model** - Data classes
- **dao** - Database operations
- **service** - Business logic
- **gui** - User interface
- **exception** - Error handling
- **util** - Helper functions
- **main** - Application entry point

### 6.3 Package Access

**File: `src/main/java/main/BankingApplication.java`**
```java
package main;                    // Declares package

import dao.MongoTransactionDao;  // Import from dao package
import dao.MongoUserDao;
import exception.AuthenticationException;  // Import from exception package
import exception.BankingException;
import model.Transaction;        // Import from model package
import model.User;
import service.BankingService;   // Import from service package
import service.BankingServiceImpl;
import util.AsyncFileLogger;     // Import from util package

public class BankingApplication {
    // Can now use classes from other packages
}
```

---

## 🧵 7. MULTITHREADING

### What is Multithreading?
**Multithreading** allows a program to execute multiple tasks simultaneously. Each task runs in its own thread.

---

### 7.1 Async File Logger (Background Thread)

#### **File: `src/main/java/util/AsyncFileLogger.java`**

```java
public static void start() {
    synchronized (AsyncFileLogger.class) {
        // Create a new thread
        Thread worker = new Thread(() -> {
            while (true) {
                try {
                    String line = LOG_QUEUE.take();   // Block until message available
                    appendToFile(line);               // Write to file
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "transaction-file-logger");  // Thread name
        
        worker.setDaemon(true);    // Dies when main thread ends
        worker.start();            // Start the thread
    }
}

public static void log(String message) {
    String line = LocalDateTime.now() + " | " + message;
    LOG_QUEUE.offer(line);  // Add to queue (non-blocking)
}
```

**Why used here?**
- **Main thread** continues banking operations without waiting
- **Worker thread** writes logs to file in background
- Uses `BlockingQueue` for thread-safe communication

**How it works:**

```
Main Thread                          Worker Thread (Daemon)
─────────────                       ──────────────────────
1. User deposits money
2. Transaction recorded
3. AsyncFileLogger.log()  ─────→    Takes message from queue
4. Immediately returns              Writes to file
5. User continues                   Goes back to waiting
```

**Example sequence:**
```java
// In BankingApplication
public void deposit() {
    bankingService.deposit(username, amount);  // Thread 1 (main)
    // Immediately returns, doesn't wait for file write
}

// In BankingServiceImpl.record()
record(transaction);
// This calls AsyncFileLogger.log() which just queues the message
// Worker thread (Thread 2) writes to file asynchronously
```

### 7.2 Thread Safety

**Thread-safe queue:**
```java
private static final BlockingQueue<String> LOG_QUEUE = 
    new LinkedBlockingQueue<>();
```

**Synchronized initialization:**
```java
synchronized (AsyncFileLogger.class) {
    if (workerStarted) {
        return;  // Already started
    }
    // Start thread only once
}
```

---

## 🗄️ 8. JDBC / DATABASE (MongoDB)

### What is JDBC/Database?
**JDBC** allows Java programs to interact with databases. This project uses **MongoDB** (NoSQL database).

---

### 8.1 MongoDB Connection

#### **File: `src/main/java/util/MongoConnection.java`**
```java
public final class MongoConnection {
    private static final MongoClient MONGO_CLIENT = 
        MongoClients.create(ConfigLoader.get("mongo.uri"));  // Connect to MongoDB
    
    private static final MongoDatabase DATABASE = 
        MONGO_CLIENT.getDatabase(ConfigLoader.get("mongo.database"));  // Select database

    private MongoConnection() {
    }

    public static MongoDatabase getDatabase() {
        return DATABASE;  // Return singleton database instance
    }
}
```

**Configuration (from `config.properties`):**
```properties
mongo.uri=mongodb://localhost:27017
mongo.database=banking_system
```

**Why used here?**
- **Singleton pattern**: Only one database connection
- **Static initialization**: Connection created once when class is loaded
- All DAOs use this single connection

---

### 8.2 Data Access Object (DAO) - UserDao

#### **File: `src/main/java/dao/MongoUserDao.java`**

**1. Save User to Database:**
```java
@Override
public void saveUser(User user) {
    Document accountDoc = new Document("accountNumber", user.getAccount().getAccountNumber())
            .append("balance", user.getAccount().getBalance())
            .append("accountType", user.getAccount().getAccountType());

    Document userDoc = new Document("username", user.getUsername())
            .append("password", user.getPassword())
            .append("account", accountDoc);

    usersCollection.insertOne(userDoc);  // INSERT into database
}
```

**MongoDB document structure:**
```json
{
  "_id": ObjectId("..."),
  "username": "john_doe",
  "password": "securepass123",
  "account": {
    "accountNumber": "ACC12345678",
    "balance": 5000.0,
    "accountType": "SAVINGS"
  }
}
```

**Where used:**
```java
// In BankingServiceImpl.java
public void register(String username, String password) throws BankingException {
    // ...
    userDao.saveUser(new User(username, password, new SavingsAccount(accountNumber, 0.0)));
    // Calls MongoUserDao.saveUser()
}
```

---

**2. Find User by Username:**
```java
@Override
public User findByUsername(String username) {
    Document doc = usersCollection
        .find(eq("username", username))  // WHERE username = ?
        .first();  // GET first matching document
    return mapDocToUser(doc);
}
```

**Where used:**
```java
// In BankingServiceImpl.java
@Override
public User login(String username, String password) throws AuthenticationException {
    User user = userDao.findByUsername(username);  // QUERY database
    if (user == null || !user.getPassword().equals(password)) {
        throw new AuthenticationException("Invalid username or password.");
    }
    return user;
}
```

---

**3. Update Balance:**
```java
@Override
public void updateBalance(String username, double newBalance) {
    usersCollection.updateOne(
        eq("username", username),          // WHERE clause
        set("account.balance", newBalance)  // SET clause
    );
}
```

**Where used:**
```java
// In BankingServiceImpl.java
@Override
public void deposit(String username, double amount) throws BankingException {
    User user = requireUser(username);
    userDao.updateBalance(username, user.getAccount().getBalance() + amount);
    // UPDATE in database
}
```

---

**4. Map Database Document to Java Object:**
```java
private User mapDocToUser(Document doc) {
    if (doc == null) {
        return null;
    }

    Document accountDoc = doc.get("account", Document.class);  // Extract embedded document
    String accountNumber = accountDoc.getString("accountNumber");
    double balance = accountDoc.getDouble("balance");

    Account account = new SavingsAccount(accountNumber, balance);
    return new User(
        doc.getString("username"), 
        doc.getString("password"), 
        account
    );
}
```

---

### 8.3 TransactionDao

#### **File: `src/main/java/dao/TransactionDao.java`** (Interface)
```java
public interface TransactionDao {
    void saveTransaction(Transaction transaction);
    List<Transaction> getTransactionsByUsername(String username);
}
```

#### **File: `src/main/java/dao/MongoTransactionDao.java`** (Implementation)
```java
public class MongoTransactionDao implements TransactionDao {
    private final MongoCollection<Document> transactionsCollection;

    @Override
    public void saveTransaction(Transaction transaction) {
        Document doc = new Document("username", transaction.getUsername())
                .append("accountNumber", transaction.getAccountNumber())
                .append("type", transaction.getType().toString())
                .append("amount", transaction.getAmount())
                .append("timestamp", transaction.getTimestamp().toString())
                .append("note", transaction.getNote());
        
        transactionsCollection.insertOne(doc);  // INSERT transaction
    }

    @Override
    public List<Transaction> getTransactionsByUsername(String username) {
        return transactionsCollection
            .find(eq("username", username))  // WHERE username = ?
            .map(this::mapDocToTransaction)
            .into(new ArrayList<>());  // Convert to List
    }
}
```

**MongoDB collection structure:**
```json
[
  {
    "_id": ObjectId("..."),
    "username": "john_doe",
    "accountNumber": "ACC12345678",
    "type": "DEPOSIT",
    "amount": 5000.0,
    "timestamp": "2025-05-06T10:30:45.123",
    "note": "Cash deposit"
  },
  {
    "_id": ObjectId("..."),
    "username": "john_doe",
    "accountNumber": "ACC12345678",
    "type": "WITHDRAW",
    "amount": 500.0,
    "timestamp": "2025-05-06T10:35:22.456",
    "note": "Cash withdrawal"
  }
]
```

---

### 8.4 Database Operations Flow

```
User Registration:
1. BankingApplication.register()
2. BankingService.register(username, password)
3. UserDao.saveUser() ─────→ MongoDB saves document
4. Success message to user

User Login:
1. BankingApplication.login()
2. BankingService.login(username, password)
3. UserDao.findByUsername() ─────→ MongoDB queries document
4. Verify password
5. Return User object or throw exception

Deposit Operation:
1. BankingApplication.deposit()
2. BankingService.deposit(username, amount)
3. UserDao.findByUsername() ─────→ Get current balance
4. UserDao.updateBalance() ─────→ UPDATE balance in MongoDB
5. TransactionDao.saveTransaction() ─────→ Insert transaction record
6. AsyncFileLogger.log() ─────→ Write to file (background thread)
```

---

## 🖥️ 9. GUI (AWT & SWING)

### What is GUI?
**GUI (Graphical User Interface)** provides visual interface for user interaction instead of console.

### Why Swing?
- **Swing** is Java's modern GUI framework
- Cross-platform (Windows, Mac, Linux)
- Built on top of AWT

---

### 9.1 JFrame - Main Window

#### **File: `src/main/java/gui/LoginFrame.java`**

```java
public class LoginFrame extends JFrame {  // Extends JFrame (main window)
    
    public LoginFrame() {
        setTitle("DYP Bank");              // Window title
        setSize(900, 600);                 // Width x Height
        setLocationRelativeTo(null);       // Center on screen
        setDefaultCloseOperation(EXIT_ON_CLOSE);  // Close app when X clicked
        
        // ... add components to frame
    }
}
```

**JFrame Properties:**
- `setTitle()` - Window title bar
- `setSize()` - Window dimensions
- `setLocationRelativeTo(null)` - Centers on screen
- `setDefaultCloseOperation()` - What happens when closed
- `add()` - Add components to window

---

### 9.2 Custom Panels - GradientPanel

#### **File: `src/main/java/gui/LoginFrame.java`** (Inner Class)

```java
class GradientPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        int width = getWidth();
        int height = getHeight();

        Color lightBlue = new Color(173, 216, 230);
        Color mediumBlue = new Color(70, 130, 180);
        Color darkBlue = new Color(25, 25, 112);

        // Create gradient from light blue to medium blue
        GradientPaint gp = new GradientPaint(
                0, 0, lightBlue,
                0, height / 2, mediumBlue,
                true
        );

        g2d.setPaint(gp);
        g2d.fillRect(0, 0, width, height);

        // Create gradient from medium blue to dark blue
        GradientPaint gp2 = new GradientPaint(
                0, height / 2, mediumBlue,
                0, height, darkBlue,
                true
        );

        g2d.setPaint(gp2);
        g2d.fillRect(0, height / 2, width, height);
    }
}
```

**Why custom panel?**
- Creates beautiful gradient background
- `paintComponent()` called automatically when panel needs repainting
- `GradientPaint` creates smooth color transition

---

### 9.3 GUI Components

```java
public LoginFrame() {
    GradientPanel panel = new GradientPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));  // Vertical layout
    add(panel);

    // Create components
    JLabel title = new JLabel("DYP Bank");
    title.setFont(new Font("Segoe UI", Font.BOLD, 40));
    title.setForeground(Color.WHITE);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    
    JLabel userLabel = new JLabel("Username");
    JTextField usernameField = new JTextField();
    
    JLabel passLabel = new JLabel("Password");
    JPasswordField passwordField = new JPasswordField();
    
    JButton loginBtn = new JButton("Login");
    JButton registerBtn = new JButton("Register");

    // Add components to panel
    panel.add(Box.createVerticalStrut(30));  // Space
    panel.add(title);
    panel.add(Box.createVerticalStrut(30));
    panel.add(userLabel);
    panel.add(usernameField);
    // ... etc
}
```

**Component Types:**
- `JLabel` - Text label
- `JTextField` - Single-line text input
- `JPasswordField` - Password input (hidden)
- `JButton` - Clickable button
- `JFrame` - Main window
- `JPanel` - Container for other components

---

### 9.4 Layout Managers

**BoxLayout (Vertical):**
```java
panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
// Components stack vertically
```

**Event Listeners:**
```java
loginBtn.addActionListener(e -> {
    String username = usernameField.getText();
    String password = new String(passwordField.getPassword());
    // Handle login
});
```

---

### 9.5 GUI Classes in Project

1. **LoginFrame** - Login screen
2. **RegisterFrame** - Registration screen
3. **DashboardFrame** - Main user dashboard
4. **DepositFrame** - Deposit money
5. **WithdrawFrame** - Withdraw money
6. **TransferFrame** - Transfer to another account
7. **BalanceFrame** - Check balance
8. **HistoryFrame** - View transaction history
9. **ProfileFrame** - User profile

Each extends `JFrame` and follows similar pattern.

---

## 📚 SUMMARY TABLE

| Concept | File(s) | Purpose | Why Used |
|---------|---------|---------|---------|
| **Classes & Objects** | User.java, Account.java, Transaction.java | Represent real-world entities | Organize data and behavior |
| **Inheritance** | SavingsAccount extends Account, AuthenticationException extends BankingException | Code reuse and hierarchy | Child classes inherit parent properties |
| **Interfaces** | UserDao, BankingService | Define contracts | Loose coupling, multiple implementations |
| **Exception Handling** | BankingException, AuthenticationException, InsufficientBalanceException | Handle errors gracefully | Prevent crashes, provide feedback |
| **File I/O** | AsyncFileLogger.java, ConfigLoader.java | Read/write files | Logging and configuration |
| **Packages** | main, model, dao, service, gui, exception, util | Organize code | Prevent naming conflicts, logical grouping |
| **Multithreading** | AsyncFileLogger.java | Background tasks | Non-blocking file writes |
| **JDBC/Database** | MongoUserDao, MongoTransactionDao, MongoConnection | Database operations | Persistent data storage |
| **GUI (Swing)** | LoginFrame, DashboardFrame, etc. | User interface | Visual interaction instead of console |

---

## 🧠 COUNTER QUESTIONS & ANSWERS

### Q1: Why did you use an abstract class `Account` instead of an interface?

**Answer:**
An **abstract class** was used because:

1. **Shared State**: Account has instance variables (`accountNumber`, `balance`) that all accounts share. Interfaces cannot have instance state (Java 8+).

2. **Constructor Logic**: Abstract class can have a protected constructor to initialize common properties. Interface cannot have constructor.

3. **Code Reuse**: Child classes inherit common methods like `getAccountNumber()`, `getBalance()`, `setBalance()`. With interface, we'd duplicate these in every implementation.

4. **Future Expansion**: If we add more account types like `CheckingAccount` or `MoneyMarketAccount`, they all need same behavior:
   ```java
   public class CheckingAccount extends Account { /* specific logic */ }
   public class MoneyMarketAccount extends Account { /* specific logic */ }
   ```

**What if we used interface?**
```java
// ❌ Cannot have instance variables
public interface Account {
    // Can't do: private String accountNumber;  // NOT ALLOWED
}
```

---

### Q2: Why is `MongoConnection` a class with only static members and a private constructor?

**Answer:**
This is the **Singleton Pattern**. Benefits:

1. **Single Connection**: Only one database connection for entire application
   ```java
   private static final MongoClient MONGO_CLIENT = MongoClients.create(...);
   ```

2. **Prevent Instantiation**: Private constructor prevents creating multiple instances
   ```java
   private MongoConnection() { }  // Cannot do: new MongoConnection()
   ```

3. **Lazy Initialization**: Connection created when class first loads, reused thereafter

4. **Thread-safe**: Static initialization is thread-safe in Java

5. **Resource Efficiency**: Creating multiple connections wastes resources

**Without singleton:**
```java
// ❌ Bad: Multiple connections
MongoClient client1 = MongoClients.create(...);
MongoClient client2 = MongoClients.create(...);
MongoClient client3 = MongoClients.create(...);  // Wasteful!
```

---

### Q3: Why use interfaces `UserDao` and `BankingService` when they have only one implementation?

**Answer:**
Even with single implementation now, interfaces provide:

1. **Future Flexibility**: Easy to add new implementations
   ```java
   // Future: Add MySQL support
   public class MySQLUserDao implements UserDao { /* ... */ }
   
   // Code using interface doesn't change:
   UserDao dao = new MySQLUserDao();  // Just change this line
   ```

2. **Testing**: Can create mock implementations
   ```java
   public class MockUserDao implements UserDao {
       @Override
       public User findByUsername(String username) {
           return new User("testuser", "pwd", ...);  // Return test data
       }
   }
   ```

3. **Design Pattern**: Follows **Dependency Inversion Principle**
   - Depend on abstractions (interfaces), not concrete classes
   - Makes code maintainable and loosely coupled

4. **Clear Contract**: Interface clearly documents what methods must be implemented

**Difference - without interface:**
```java
// ❌ Bad: Tightly coupled
public class BankingApplication {
    private MongoUserDao userDao = new MongoUserDao();  // Hard dependency
}

// ✅ Good: Loosely coupled
public class BankingApplication {
    private UserDao userDao;  // Depends on interface
    
    public BankingApplication(UserDao userDao) {
        this.userDao = userDao;  // Can inject any implementation
    }
}
```

---

### Q4: Why is the transaction logger asynchronous (multithreaded) instead of synchronous?

**Answer:**
**Performance**: Synchronous = blocking, Asynchronous = non-blocking

**Synchronous (❌ Bad):**
```java
public void deposit() {
    // ... deposit logic ...
    writeToFile();  // Wait for file write (slow)
    // User waits, feels sluggish
}
```

**Asynchronous (✅ Good):**
```java
public void deposit() {
    // ... deposit logic ...
    asyncLogger.log();  // Queue message (fast)
    // Immediately return, user happy
    
    // Worker thread writes to file in background
}
```

**Why file I/O is slow?**
- Disk access is 1000x slower than memory
- If user does 10 transactions, file writes happen in background
- 10 writes × 100ms each = 1 second saved!

**Thread-safety ensured by:**
```java
BlockingQueue<String> LOG_QUEUE = new LinkedBlockingQueue<>();
// Thread-safe queue handles concurrent access
```

---

### Q5: Why use custom exceptions (`InsufficientBalanceException`, `AuthenticationException`) instead of generic `Exception`?

**Answer:**
**Specific exceptions** provide:

1. **Clarity**: Specific exception name tells what went wrong
   ```java
   // ❌ Generic - unclear
   catch (Exception e) { }
   
   // ✅ Specific - clear
   catch (InsufficientBalanceException e) { }
   ```

2. **Different Handling**: Different exceptions need different responses
   ```java
   try {
       bankingService.withdraw(user, amount);
   } catch (InsufficientBalanceException e) {
       // Suggest adding money
       System.out.println("Please deposit more funds");
   } catch (BankingException e) {
       // Generic error handling
       System.out.println("Banking error: " + e.getMessage());
   }
   ```

3. **Exception Hierarchy**: Specific exceptions extend generic parent
   ```java
   public class InsufficientBalanceException extends BankingException
   // Can catch by parent or specific child
   ```

4. **Client Code Logic**: Different exceptions trigger different actions
   ```java
   @Override
   public void withdraw(String username, double amount) throws BankingException {
       if (amount <= 0) 
           throw new BankingException("Invalid amount");
       
       if (balance < amount)
           throw new InsufficientBalanceException("Not enough funds");  // Specific!
   }
   ```

---

### Q6: What happens if MongoDB server is not running?

**Answer:**
1. **Connection Error**: `MongoClients.create()` will fail
2. **Exception Type**: Throws `MongoSocketOpenException` or similar
3. **Application Startup**: App won't start
4. **Solution**:
   - Ensure MongoDB server is running: `mongod`
   - Update connection string in `config.properties`
   - Add error handling in `MongoConnection`

---

### Q7: Why is `BankingApplication` console-based when there are GUI classes?

**Answer:**
**Both implementations provided**:

1. **Console version** (`BankingApplication.java`):
   - Demonstrates core logic
   - Easier to test
   - Simpler to understand OOP concepts
   - Used in development/testing

2. **GUI version** (Swing classes):
   - User-friendly interface
   - Professional appearance
   - Better user experience
   - Used for production

**Typical usage:**
- Console for testing: `mvn exec:java -Dexec.mainClass="main.BankingApplication"`
- GUI for users: `java -cp ... LoginFrame`

---

### Q8: How is inheritance used beyond Account and Exception classes?

**Answer:**
Inheritance appears in:

1. **Account Hierarchy:**
   ```java
   Account (parent)
   └── SavingsAccount (child)
   ```

2. **Exception Hierarchy:**
   ```java
   Exception (Java's)
   └── BankingException (parent)
       ├── AuthenticationException (child)
       ├── InsufficientBalanceException (child)
       └── UserAlreadyExistsException (child)
   ```

3. **Swing GUI Components:**
   ```java
   JComponent (parent)
   ├── JFrame (parent of LoginFrame)
   ├── JPanel (parent of GradientPanel)
   └── ...
   ```

4. **Future account types:**
   ```java
   Account (parent)
   ├── SavingsAccount (existing)
   ├── CheckingAccount (future)
   ├── BusinessAccount (future)
   └── MoneyMarketAccount (future)
   ```

---

### Q9: Why is `BankingServiceImpl` injected with DAOs instead of creating them internally?

**Answer:**
**Dependency Injection** pattern provides:

1. **Testability:**
   ```java
   // Production
   BankingService service = new BankingServiceImpl(
       new MongoUserDao(),
       new MongoTransactionDao()
   );
   
   // Testing
   BankingService service = new BankingServiceImpl(
       new MockUserDao(),      // Test implementation
       new MockTransactionDao()
   );
   ```

2. **Flexibility:**
   ```java
   // Easy to switch implementation
   new BankingServiceImpl(new MySQLUserDao(), new MySQLTransactionDao());
   ```

3. **Loose Coupling:**
   - `BankingServiceImpl` doesn't know or care which DAO implementation
   - Only knows the interface contract

4. **Separation of Concerns:**
   - Service only cares about business logic
   - Doesn't manage DAO creation

---

### Q10: Why use packages even though project is small?

**Answer:**
**Packages are essential for**:

1. **Code Organization:**
   - Easy to find classes by function
   - Navigate large projects
   - Future team members understand structure

2. **Namespace Management:**
   - Two classes can have same name in different packages
   - Prevents conflicts

3. **Access Control:**
   - Package-private classes not accessible outside package
   - Encapsulation

4. **Scalability:**
   - Small project grows to 100+ classes
   - Without packages, chaos!
   - Proper structure from start saves refactoring later

5. **Industry Standard:**
   ```
   ✅ Good package structure (this project)
   ❌ All classes in default package (bad practice)
   ```

---

### Q11: What's the role of `ConfigLoader` and why is it a utility?

**Answer:**
**ConfigLoader Purpose:**

1. **Externalize Configuration:**
   ```java
   // ✅ Good: Configuration in file
   mongo.uri=mongodb://localhost:27017
   
   // ❌ Bad: Hardcoded
   String uri = "mongodb://localhost:27017";
   ```

2. **Easy Changes:**
   - Change connection string without recompiling
   - Different configs for dev/test/production

3. **Why Utility Class:**
   ```java
   public final class ConfigLoader {
       private static final Map<String, String> CONFIG = ...;
       
       private ConfigLoader() { }  // No instantiation
       
       public static String get(String key) {  // Static method
           return CONFIG.get(key);
       }
   }
   ```

4. **Usage:**
   ```java
   String dbUrl = ConfigLoader.get("mongo.uri");
   String dbName = ConfigLoader.get("mongo.database");
   ```

---

### Q12: How would you add a new account type (CheckingAccount) to the project?

**Answer:**
**Steps to add CheckingAccount:**

1. **Create new class extending Account:**
   ```java
   // File: src/main/java/model/CheckingAccount.java
   package model;

   public class CheckingAccount extends Account {
       private double monthlyFee = 50.0;
       
       public CheckingAccount(String accountNumber, double balance) {
           super(accountNumber, balance);
       }

       @Override
       public String getAccountType() {
           return "CHECKING";
       }

       public double getMonthlyFee() {
           return monthlyFee;
       }
   }
   ```

2. **Update registration to allow selection:**
   ```java
   // In BankingApplication or GUI
   System.out.println("Account Type:");
   System.out.println("1. Savings");
   System.out.println("2. Checking");
   
   Account account;
   if (choice == 1) {
       account = new SavingsAccount(accountNumber, 0.0);
   } else {
       account = new CheckingAccount(accountNumber, 0.0);
   }
   ```

3. **Update MongoDB mapper:**
   ```java
   // In MongoUserDao.mapDocToUser()
   String accountType = accountDoc.getString("accountType");
   Account account;
   
   if ("SAVINGS".equals(accountType)) {
       account = new SavingsAccount(accountNumber, balance);
   } else if ("CHECKING".equals(accountType)) {
       account = new CheckingAccount(accountNumber, balance);
   }
   ```

4. **Everything else works** (thanks to polymorphism):
   - DAO automatically stores/retrieves new type
   - Service doesn't need changes
   - GUI automatically works

**This shows power of inheritance and polymorphism!**

---

## 🎓 STUDENT EXPLANATION SCRIPT

**For explaining to teacher:**

"Sir/Ma'am, this is a Banking Application demonstrating all OOPS concepts.

1. **Classes & Objects**: We created classes like User, Account, Transaction representing real-world entities. Objects are instances created from these classes.

2. **Inheritance**: Account is an abstract parent class. SavingsAccount extends Account and inherits properties like accountNumber and balance. Similarly, BankingException is parent of AuthenticationException.

3. **Interfaces**: UserDao and BankingService are interfaces defining contracts. Different implementations can be created without changing code using them.

4. **Exception Handling**: We have custom exceptions (InsufficientBalanceException, AuthenticationException) for specific errors. They're thrown in methods like withdraw() and caught in the application.

5. **File I/O**: ConfigLoader reads configuration from file. AsyncFileLogger writes transaction logs to file asynchronously.

6. **Packages**: Code is organized into packages - model (data), dao (database), service (logic), gui (interface), exception (errors), util (helpers).

7. **Multithreading**: AsyncFileLogger uses a background worker thread to write logs without blocking user operations.

8. **Database**: MongoConnection provides singleton database connection. DAOs handle CRUD operations - saving users, finding transactions, updating balances.

9. **GUI**: Swing classes (JFrame, JPanel, JButton) create professional user interface with gradient panels and event listeners."

