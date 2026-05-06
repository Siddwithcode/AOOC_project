# 📊 Banking Application - Visual Diagrams & Quick Reference

## 1. ARCHITECTURE DIAGRAM

```
┌─────────────────────────────────────────────────────────────────┐
│                        USER INTERFACE                            │
│                      (GUI - Swing)                              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  LoginFrame | RegisterFrame | DashboardFrame | ...     │   │
│  │  (JFrame, JPanel, JButton, JTextField)                 │   │
│  └─────────────────────────────────────────────────────────┘   │
└────────────────────────────┬────────────────────────────────────┘
                             │ uses
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    APPLICATION LAYER                             │
│                (BankingApplication.java)                        │
│                   (Main entry point)                            │
└────────────────────────────┬────────────────────────────────────┘
                             │ uses
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    SERVICE LAYER                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  << interface >> BankingService                         │   │
│  │  - register()                                           │   │
│  │  - login()                                              │   │
│  │  - deposit()                                            │   │
│  │  - withdraw()                                           │   │
│  │  - transfer()                                           │   │
│  └─────────────────────────────────────────────────────────┘   │
│                          △                                       │
│                          │ implements                            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  BankingServiceImpl                                      │   │
│  │  - register()  [with validation]                        │   │
│  │  - login()     [with auth]                              │   │
│  │  - deposit()   [updates balance]                        │   │
│  └─────────────────────────────────────────────────────────┘   │
└────────────────────────────┬────────────────────────────────────┘
                             │ uses
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                     DATA ACCESS LAYER                            │
│  ┌──────────────────────────┬──────────────────────────────┐   │
│  │ << interface >>          │ << interface >>              │   │
│  │ UserDao                  │ TransactionDao              │   │
│  │ - saveUser()             │ - saveTransaction()         │   │
│  │ - findByUsername()       │ - getTransactionsByUser()   │   │
│  │ - updateBalance()        │                             │   │
│  └──────────────────┬───────┴──────────────────┬──────────┘   │
│                     │ implements               │ implements    │
│  ┌──────────────────────────┬──────────────────────────────┐   │
│  │ MongoUserDao             │ MongoTransactionDao         │   │
│  │ - CRUD for users         │ - CRUD for transactions     │   │
│  └──────────────────┬───────┴──────────────────┬──────────┘   │
└─────────────────────┼──────────────────────────┼────────────────┘
                      │ uses                     │ uses
                      ▼                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                     DATABASE LAYER                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  MongoConnection (Singleton)                            │   │
│  │  - getDatabase() : MongoDatabase                        │   │
│  │                                                         │   │
│  │  MongoDB                                                │   │
│  │  ├── users collection (User documents)                  │   │
│  │  └── transactions collection (Transaction documents)   │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘

CROSS-CUTTING CONCERNS:
├── util.ConfigLoader        → Reads configuration
├── util.AsyncFileLogger     → Logs to file (async)
└── exception.*              → Custom exceptions
```

---

## 2. INHERITANCE HIERARCHY

### Account Inheritance:
```
┌─────────────────────────┐
│  abstract Account       │
│  ─────────────────────  │
│  - accountNumber        │  ◄─── Parent/Abstract Class
│  - balance              │
│  - getBalance()         │
│  - setBalance()         │
│  ┌ abstract getter      │
│  └ getAccountType()     │
└────────────┬────────────┘
             │ extends
             ▼
┌─────────────────────────────────┐
│  SavingsAccount                 │
│  ─────────────────────────────  │  ◄─── Child Class
│  + getAccountType() : SAVINGS   │  
│                                 │
│  [Can add later:                │
│   - interestRate()              │
│   - calculateInterest()]        │
└─────────────────────────────────┘

FUTURE ACCOUNT TYPES:
    ├── CheckingAccount      (extends Account)
    ├── MoneyMarketAccount   (extends Account)
    └── BusinessAccount      (extends Account)
```

### Exception Inheritance:
```
┌─────────────────────────────────┐
│  Exception (Java built-in)      │  ◄─── Root
└────────────┬────────────────────┘
             │ extends
             ▼
┌─────────────────────────────────┐
│  BankingException               │  ◄─── Parent
│  ─────────────────────────────  │
│  + message: String              │
└────────┬───────────┬──────┬─────┘
         │ extends   │      │ extends
         │           │      └─────────────────────┐
         ▼           ▼                             ▼
    ┌─────────────────────┐  ┌──────────────────────────────┐
    │ Auth...Exception    │  │ Insufficient...Exception     │
    │ (Login failed)      │  │ (Withdraw failed)            │
    └─────────────────────┘  └──────────────────────────────┘
    
    ┌──────────────────────────┐
    │ UserAlreadyExists...     │
    │ (Register duplicate)     │
    └──────────────────────────┘

catch (BankingException e)           ◄─── Catches ANY banking exception
catch (AuthenticationException e)    ◄─── Catches SPECIFIC exception
```

---

## 3. INTERFACE IMPLEMENTATION PATTERNS

### UserDao Interface Pattern:
```
┌──────────────────────────────────┐
│  << interface >> UserDao         │
│  ──────────────────────────────  │
│  + saveUser(User)                │
│  + findByUsername(String)        │
│  + findByAccountNumber(String)   │
│  + updateBalance(String, double) │
└──────────────┬───────────────────┘
               │
               │ can be implemented by:
               │
       ┌───────┼────────────────────────────┐
       │       │                            │
       ▼       ▼                            ▼
   ┌─────────────────┐  ┌──────────────┐  ┌──────────────┐
   │ MongoUserDao    │  │ MySQLUserDao │  │ PostgresUserD│
   │ (Current)       │  │ (Future)     │  │ (Future)     │
   └─────────────────┘  └──────────────┘  └──────────────┘
   
USE IN SERVICE:
┌────────────────────────────────────┐
│ BankingServiceImpl                  │
│                                    │
│ private UserDao userDao;  ◄────┐   │  Any implementation works!
│                                │   │
│ public BankingServiceImpl(      │   │
│     UserDao userDao            │───┘
│ ) { ... }                       │
└────────────────────────────────────┘
```

### BankingService Interface Pattern:
```
┌────────────────────────────────────────┐
│  << interface >> BankingService        │
│  ──────────────────────────────────── │
│  + register(String, String)            │
│  + login(String, String)               │
│  + deposit(String, double)             │
│  + withdraw(String, double)            │
│  + transfer(String, String, double)    │
│  + checkBalance(String)                │
│  + getTransactionHistory(String)       │
└──────────────────┬─────────────────────┘
                   │
                   │ implements
                   ▼
        ┌──────────────────────┐
        │ BankingServiceImpl    │
        │ - All business logic │
        └──────────────────────┘
        
USE IN APPLICATION:
┌──────────────────────────────────┐
│ BankingApplication               │
│                                  │
│ private BankingService service;  │  Can be swapped with different
│                                  │  implementations
│ bankingService.deposit(...)      │
│ bankingService.withdraw(...)     │
└──────────────────────────────────┘
```

---

## 4. PACKAGE STRUCTURE WITH EXAMPLES

```
com.banking
│
├── main                                 ◄─── Application Start
│   ├── BankingApplication              (Console app)
│   └── AppLauncher                     (Entry point)
│
├── model                                ◄─── Data Models
│   ├── User
│   │   └── username, password, account
│   ├── Account (abstract)
│   │   └── accountNumber, balance
│   ├── SavingsAccount
│   │   └── extends Account, type="SAVINGS"
│   ├── Transaction
│   │   └── username, type, amount, timestamp
│   └── TransactionType (enum)
│       ├── DEPOSIT
│       ├── WITHDRAW
│       └── TRANSFER
│
├── dao                                  ◄─── Data Access Layer
│   ├── UserDao (interface)
│   │   └── saveUser(), findByUsername(), updateBalance()
│   ├── MongoUserDao (implementation)
│   │   └── MongoDB logic
│   ├── TransactionDao (interface)
│   │   └── saveTransaction(), getTransactionsByUsername()
│   └── MongoTransactionDao (implementation)
│       └── MongoDB logic
│
├── service                              ◄─── Business Logic Layer
│   ├── BankingService (interface)
│   │   └── register(), login(), deposit(), withdraw()...
│   └── BankingServiceImpl (implementation)
│       └── Validation + database calls
│
├── gui                                  ◄─── User Interface (Swing)
│   ├── LoginFrame (JFrame)
│   │   └── username, password inputs
│   ├── RegisterFrame (JFrame)
│   │   └── registration form
│   ├── DashboardFrame (JFrame)
│   │   └── main menu
│   ├── DepositFrame (JFrame)
│   │   └── deposit form
│   ├── WithdrawFrame (JFrame)
│   │   └── withdraw form
│   ├── TransferFrame (JFrame)
│   │   └── transfer form
│   ├── BalanceFrame (JFrame)
│   │   └── shows balance
│   ├── HistoryFrame (JFrame)
│   │   └── transaction history
│   └── ProfileFrame (JFrame)
│       └── user profile
│
├── exception                            ◄─── Error Handling
│   ├── BankingException (parent)
│   ├── AuthenticationException
│   ├── InsufficientBalanceException
│   └── UserAlreadyExistsException
│
└── util                                 ◄─── Utilities
    ├── ConfigLoader
    │   └── Reads config.properties
    ├── MongoConnection (Singleton)
    │   └── MongoDB connection
    └── AsyncFileLogger
        └── Background file logging

BENEFITS:
✓ Easy to find related classes
✓ Prevents naming conflicts
✓ Controls access (package-private)
✓ Professional organization
✓ Scales to 1000+ classes
```

---

## 5. CLASS COMPOSITION (HAS-A Relationships)

```
┌──────────────────────────────────────────────────┐
│ User                                             │
│ ────────────────────────────────────────────────│
│ - username: String                              │
│ - password: String                              │
│ - account: Account  ◄───── HAS-A                │
└──────────────────────┬──────────────────────────┘
                       │ composition
                       ▼
┌──────────────────────────────────────────────────┐
│ Account (abstract)                              │
│ ────────────────────────────────────────────────│
│ - accountNumber: String                         │
│ - balance: double                               │
└──────────────────────────────────────────────────┘

EXAMPLE OBJECT CREATION:
User john = new User(
    "john_doe",
    "password123",
    new SavingsAccount("ACC12345678", 5000.0)
);

john.getAccount().getBalance()  → 5000.0
john.getAccount().getAccountType()  → "SAVINGS"
```

---

## 6. METHOD CALL FLOW (Deposit Transaction)

```
USER ACTION: Click "Deposit" Button
│
├─► GUI.DepositFrame
│   └─► getBankingService().deposit(username, amount)
│
├─► service.BankingServiceImpl.deposit()
│   │
│   ├─► Validate amount > 0
│   ├─► Check user exists
│   │
│   ├─► dao.UserDao.updateBalance()
│   │   └─► MongoDB: UPDATE users SET balance = newBalance
│   │
│   ├─► Create new Transaction object
│   │
│   ├─► dao.TransactionDao.saveTransaction()
│   │   └─► MongoDB: INSERT INTO transactions
│   │
│   ├─► util.AsyncFileLogger.log()
│   │   │
│   │   └─► (Background Thread)
│   │       └─► Write to logs/transactions.log
│   │
│   └─► Return success to GUI
│
└─► GUI shows "✅ Deposit Successful!"

KEY POINT: Everything happens through interfaces/contracts
- Service doesn't know it's MongoDB
- Application doesn't know service implementation
- Easy to test and replace components
```

---

## 7. MULTITHREADING FLOW

```
MAIN THREAD (User Operations)          WORKER THREAD (Logging)
─────────────────────────────────      ────────────────────────

1. User deposits money
   │
2. BankingServiceImpl.deposit()
   │
3. record() called
   │
4. AsyncFileLogger.log()               ◄─── Non-blocking call
   │                                       (Message queued)
5. Returns immediately ──────┐         
   │                         │         
6. User sees success         │         BlockingQueue
   │                         │         (Thread-safe)
7. User can deposit again    │         │
   │                         │         │
8. User does another txn     │         ▼
   │                         │    Worker takes message
   │                         │    │
   │                         │    ▼
   │                         │ Writes to file
   │                         │
   │                         ▼
   │                    Waits for next
   │                    message...

BENEFITS:
✓ User doesn't wait for slow file I/O
✓ Multiple transactions queued efficiently
✓ File writes happen in background
✓ Responsive user experience
```

---

## 8. EXCEPTION HANDLING FLOW

```
try {
    bankingService.withdraw(username, amount);
}
catch (InsufficientBalanceException e) {
    // Handle specific case
    System.out.println("Please add funds");
}
catch (BankingException e) {
    // Handle generic case
    System.out.println("Error: " + e.getMessage());
}

EXCEPTION HIERARCHY CHAIN:
Exception (Java)
    │ extends
    ▼
BankingException
    │
    ├─ throws
    │  └─ InsufficientBalanceException (catch this if balance < amount)
    │  └─ AuthenticationException (catch this if login fails)
    │  └─ UserAlreadyExistsException (catch this if duplicate user)
    │
    └─ Any other BankingException

CATCHING STRATEGIES:

Strategy 1: Catch specific
catch (InsufficientBalanceException e) { ... }

Strategy 2: Catch parent (all children)
catch (BankingException e) { ... }

Strategy 3: Catch all
catch (Exception e) { ... }

BEST PRACTICE: Catch most specific first!
try {
    // risky code
}
catch (InsufficientBalanceException e) {  ◄─── Most specific
    // ...
}
catch (AuthenticationException e) {       ◄─── Specific
    // ...
}
catch (BankingException e) {              ◄─── Parent
    // ...
}
```

---

## 9. CONFIGURATION FLOW

```
config.properties
(Source file)
│
├─► mongo.uri=mongodb://localhost:27017
├─► mongo.database=banking_system
├─► mongo.users.collection=users
├─► mongo.transactions.collection=transactions
└─► transaction.log.file=logs/transactions.log

             │
             │ ClassLoader reads at startup
             ▼

    ConfigLoader.class loaded
    │
    ├─► Static initializer { }
    │   └─► Properties.load(config.properties)
    │       └─► Populates static CONFIG map
    │
    └─► CONFIG ready for entire app

             │
             │ Any class can call:
             ▼

    String mongoUri = ConfigLoader.get("mongo.uri");
    String dbName = ConfigLoader.get("mongo.database");

BENEFITS:
✓ No hardcoding
✓ Easy to change (dev/test/prod configs)
✓ Loaded once (efficient)
✓ Accessible everywhere
```

---

## 10. DATABASE DOCUMENT STRUCTURE

### Users Collection:
```json
{
  "_id": ObjectId("507f1f77bcf86cd799439011"),
  "username": "john_doe",
  "password": "securepass123",
  "account": {
    "accountNumber": "ACC12345678",
    "balance": 5000.0,
    "accountType": "SAVINGS"
  }
}

{
  "_id": ObjectId("507f1f77bcf86cd799439012"),
  "username": "jane_smith",
  "password": "password456",
  "account": {
    "accountNumber": "ACC87654321",
    "balance": 10000.0,
    "accountType": "SAVINGS"
  }
}
```

### Transactions Collection:
```json
{
  "_id": ObjectId("507f1f77bcf86cd799439013"),
  "username": "john_doe",
  "accountNumber": "ACC12345678",
  "type": "DEPOSIT",
  "amount": 5000.0,
  "timestamp": "2025-05-06T10:30:45.123",
  "note": "Cash deposit"
}

{
  "_id": ObjectId("507f1f77bcf86cd799439014"),
  "username": "john_doe",
  "accountNumber": "ACC12345678",
  "type": "TRANSFER",
  "amount": 1000.0,
  "timestamp": "2025-05-06T10:35:22.456",
  "note": "Transferred to ACC87654321"
}

{
  "_id": ObjectId("507f1f77bcf86cd799439015"),
  "username": "john_doe",
  "accountNumber": "ACC12345678",
  "type": "WITHDRAW",
  "amount": 500.0,
  "timestamp": "2025-05-06T10:40:10.789",
  "note": "Cash withdrawal"
}
```

---

## 11. QUICK REFERENCE TABLE

| Concept | Implementation | Files | Why |
|---------|---|---|---|
| **Classes** | User, Account, Transaction | model/ | Encapsulate data |
| **Objects** | `new User(...)` | main/, service/ | Runtime instances |
| **Inheritance** | `extends Account`, `extends Exception` | model/, exception/ | Code reuse |
| **Interfaces** | `implements UserDao` | dao/, service/ | Contracts & flexibility |
| **Exceptions** | `throw InsufficientBalanceException` | service/ | Error handling |
| **File I/O** | ConfigLoader, AsyncFileLogger | util/ | Persistence & logging |
| **Packages** | model, dao, service, gui | src/main/java/ | Organization |
| **Threads** | AsyncFileLogger Worker | util/ | Non-blocking I/O |
| **Database** | MongoUserDao, MongoConnection | dao/, util/ | Data persistence |
| **GUI** | LoginFrame, JPanel, JButton | gui/ | User interface |

---

## 12. STUDENT TALKING POINTS

### For explaining to teacher:

**Opening:**
"Sir/Ma'am, I developed a Banking Application that demonstrates all 9 OOPS concepts comprehensively."

**Structure:**
"The project is organized into logical packages - model layer stores data, dao layer handles database, service layer contains business logic, gui layer provides interface, and utility packages handle cross-cutting concerns."

**Concepts:**
1. **Classes & Objects:** "User, Account, Transaction are classes I created. Each represents a real-world entity. Objects are instances - when a user registers, a new User object is created."

2. **Inheritance:** "Account is abstract parent. SavingsAccount extends Account to inherit accountNumber and balance. This avoids code duplication."

3. **Interfaces:** "UserDao is interface defining database contract. MongoUserDao implements it. If we switch to MySQL, we just create MySQLUserDao without changing service code."

4. **Exception Handling:** "We have custom exceptions - InsufficientBalanceException thrown when balance is low, AuthenticationException for login failure. This provides clear error messages."

5. **File I/O:** "ConfigLoader reads MongoDB connection from properties file. AsyncFileLogger writes transaction logs to file asynchronously."

6. **Packages:** "Code organized into 7 packages - model (data), dao (database), service (logic), gui (interface), exception (errors), util (helpers). Easy to maintain and locate classes."

7. **Multithreading:** "AsyncFileLogger uses background thread so file writes don't block user operations. User sees instant feedback."

8. **Database:** "MongoConnection is singleton providing single database connection. DAOs map MongoDB documents to Java objects using CRUD operations."

9. **GUI:** "Swing components (JFrame, JPanel, JButton) provide graphical interface. GradientPanel demonstrates painting custom graphics."

**Conclusion:**
"The project demonstrates professional architecture - separation of concerns, loose coupling through interfaces, clean layering, and proper error handling."

---

## 13. TIPS FOR PRESENTATION

✅ **DO:**
- Explain WHY each concept is used, not just WHAT it does
- Show how concepts interact (e.g., interface used by service)
- Give real examples from your code
- Explain benefits (reusability, testability, maintainability)
- Mention future extensibility (new account types, new DAOs)

❌ **DON'T:**
- Just read code definitions
- Try to memorize everything
- Overcomplicate explanations
- Say "I don't know" - explain why you made that choice

💡 **KEY PHRASES:**
- "This follows the Dependency Injection pattern..."
- "This is loosely coupled - can be easily extended..."
- "This separates concerns - each class has one responsibility..."
- "This is scalable - if we add new features..."
- "This promotes code reuse through..."

