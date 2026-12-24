package org.infusedpvp.features.types.trades.task;

import java.util.Iterator;

import org.infusedpvp.features.types.trades.data.TradeRequest;

public class TradeRequestTask implements Runnable {
    public void run() {
        Iterator<TradeRequest> it = TradeRequest.iterator();
        while (it.hasNext()) {
            TradeRequest request = it.next();

            if (request.isExpired() || request.isInvalid())
                it.remove();
        }
    }
}


