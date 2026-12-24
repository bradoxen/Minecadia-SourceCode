package org.infusedpvp.modules.database.mongo.subscriber;

import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public class CommandSubscriber implements Subscriber<Object> {
  private final long requested;
  
  public CommandSubscriber() {
    this(1L);
  }
  
  public CommandSubscriber(long requested) {
    this.requested = requested;
  }
  
  public void onSubscribe(Subscription subscription) {
    subscription.request(this.requested);
  }
  
  public void onNext(Object o) {}
  
  public void onError(Throwable throwable) {
    throwable.printStackTrace();
  }
  
  public void onComplete() {}
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */