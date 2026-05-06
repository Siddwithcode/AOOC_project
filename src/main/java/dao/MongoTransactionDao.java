package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import model.Transaction;
import model.TransactionType;
import org.bson.Document;
import util.ConfigLoader;
import util.MongoConnection;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Sorts.descending;

public class MongoTransactionDao implements TransactionDao {
    private final MongoCollection<Document> transactionsCollection;

    public MongoTransactionDao() {
        MongoDatabase database = MongoConnection.getDatabase();
        this.transactionsCollection = database.getCollection(ConfigLoader.get("mongo.transactions.collection"));
    }

    @Override
    public void saveTransaction(Transaction transaction) {
        Document doc = new Document("username", transaction.getUsername())
                .append("accountNumber", transaction.getAccountNumber())
                .append("type", transaction.getType().name())
                .append("amount", transaction.getAmount())
                .append("timestamp", transaction.getTimestamp().toString())
                .append("note", transaction.getNote());

        transactionsCollection.insertOne(doc);
    }

    @Override
    public List<Transaction> getTransactionsByUsername(String username) {
        List<Transaction> transactions = new ArrayList<>();

        try (MongoCursor<Document> cursor = transactionsCollection.find(eq("username", username))
                .sort(descending("timestamp"))
                .iterator()) {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                Transaction transaction = new Transaction(
                        doc.getString("username"),
                        doc.getString("accountNumber"),
                        TransactionType.valueOf(doc.getString("type")),
                        doc.getDouble("amount"),
                        LocalDateTime.parse(doc.getString("timestamp")),
                        doc.getString("note")
                );
                transactions.add(transaction);
            }
        }

        return transactions;
    }
}
