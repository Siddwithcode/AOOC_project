package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import model.Account;
import model.SavingsAccount;
import model.User;
import org.bson.Document;
import util.ConfigLoader;
import util.MongoConnection;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

public class MongoUserDao implements UserDao {
    private final MongoCollection<Document> usersCollection;

    public MongoUserDao() {
        MongoDatabase database = MongoConnection.getDatabase();
        this.usersCollection = database.getCollection(ConfigLoader.get("mongo.users.collection"));
    }

    @Override
    public void saveUser(User user) {
        Document accountDoc = new Document("accountNumber", user.getAccount().getAccountNumber())
                .append("balance", user.getAccount().getBalance())
                .append("accountType", user.getAccount().getAccountType());

        Document userDoc = new Document("username", user.getUsername())
                .append("password", user.getPassword())
                .append("account", accountDoc);

        usersCollection.insertOne(userDoc);
    }

    @Override
    public User findByUsername(String username) {
        Document doc = usersCollection.find(eq("username", username)).first();
        return mapDocToUser(doc);
    }

    @Override
    public User findByAccountNumber(String accountNumber) {
        Document doc = usersCollection.find(eq("account.accountNumber", accountNumber)).first();
        return mapDocToUser(doc);
    }

    @Override
    public void updateBalance(String username, double newBalance) {
        usersCollection.updateOne(eq("username", username), set("account.balance", newBalance));
    }

    private User mapDocToUser(Document doc) {
        if (doc == null) {
            return null;
        }

        Document accountDoc = doc.get("account", Document.class);
        String accountNumber = accountDoc.getString("accountNumber");
        double balance = accountDoc.getDouble("balance");

        Account account = new SavingsAccount(accountNumber, balance);
        return new User(doc.getString("username"), doc.getString("password"), account);
    }
}
