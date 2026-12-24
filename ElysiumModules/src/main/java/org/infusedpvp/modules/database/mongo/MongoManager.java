package org.infusedpvp.modules.database.mongo;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import java.util.Collections;

public class MongoManager {
  private static MongoClient mongoClient;
  private static com.mongodb.client.MongoClient syncClient;
  private static boolean enabled = false; // <--- flag

  /**
   * Enable/disable Mongo usage
   */
  public static void setEnabled(boolean value) {
    enabled = value;
  }

  public static boolean isEnabled() {
    return enabled;
  }

  /**
   * Connect to MongoDB if enabled.
   */
  public static void connect(String host, int port, boolean authenticate,
                             String username, String password, String authDb) {
    if (!enabled) {
      return; // skip if not enabled
    }

    MongoClientSettings.Builder settings = MongoClientSettings.builder()
            .applyToClusterSettings(builder ->
                    builder.hosts(Collections.singletonList(new ServerAddress(host, port))));

    if (authenticate && username != null && !username.isEmpty() && password != null) {
      settings.credential(MongoCredential.createCredential(username, authDb, password.toCharArray()));
    }

    mongoClient = MongoClients.create(settings.build());
    syncClient = com.mongodb.client.MongoClients.create(settings.build());
  }

  public static MongoClient getMongoClient() {
    return mongoClient;
  }

  public static com.mongodb.client.MongoClient getSyncClient() {
    return syncClient;
  }

  /**
   * Check if a Mongo connection exists.
   */
  public static boolean isConnected() {
    return enabled && mongoClient != null && syncClient != null;
  }

  /**
   * Get a wrapped collection (safe).
   */
  public static Collection getCollection(String database, String collection) {
    if (!isConnected()) {
      return null; // safe: return null if disabled
    }
    return new Collection(
            syncClient.getDatabase(database).getCollection(collection),
            mongoClient.getDatabase(database).getCollection(collection)
    );
  }

  /**
   * Close both clients safely.
   */
  public static void close() {
    try {
      if (mongoClient != null) {
        mongoClient.close();
        mongoClient = null;
      }
      if (syncClient != null) {
        syncClient.close();
        syncClient = null;
      }
    } catch (Exception ignored) {}
  }
}
