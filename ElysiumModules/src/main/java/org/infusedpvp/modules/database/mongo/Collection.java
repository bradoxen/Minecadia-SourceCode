package org.infusedpvp.modules.database.mongo;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class Collection {
  private final MongoCollection<Document> sync;
  
  private final com.mongodb.reactivestreams.client.MongoCollection<Document> async;
  
  public MongoCollection<Document> getSync() {
    return this.sync;
  }
  
  public com.mongodb.reactivestreams.client.MongoCollection<Document> getAsync() {
    return this.async;
  }
  
  public Collection(MongoCollection<Document> sync, com.mongodb.reactivestreams.client.MongoCollection<Document> async) {
    this.sync = sync;
    this.async = async;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */