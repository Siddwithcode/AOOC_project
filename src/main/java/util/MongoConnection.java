package util;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public final class MongoConnection {
    private static final MongoClient MONGO_CLIENT = MongoClients.create(ConfigLoader.get("mongo.uri"));
    private static final MongoDatabase DATABASE = MONGO_CLIENT.getDatabase(ConfigLoader.get("mongo.database"));

    private MongoConnection() {
    }

    public static MongoDatabase getDatabase() {
        return DATABASE;
    }
}
