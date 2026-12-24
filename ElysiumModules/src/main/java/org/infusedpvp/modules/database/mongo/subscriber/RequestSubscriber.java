package org.infusedpvp.modules.database.mongo.subscriber;

import org.bson.Document;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public abstract class RequestSubscriber implements Subscriber<Document> {
  private final long requested;
  
  public RequestSubscriber() {
    this(1L);
  }
  
  public RequestSubscriber(long requested) {
    this.requested = requested;
  }
  
  public void onSubscribe(Subscription subscription) {
    subscription.request(this.requested);
  }
  
  public void onComplete() {}
  
  public void onError(Throwable throwable) {
    throwable.printStackTrace();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */