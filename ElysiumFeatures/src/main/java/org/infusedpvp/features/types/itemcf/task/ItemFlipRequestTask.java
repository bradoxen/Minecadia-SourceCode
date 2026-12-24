package org.infusedpvp.features.types.itemcf.task;

import java.util.Iterator;

import org.infusedpvp.features.types.itemcf.data.ItemFlipRequest;

public class ItemFlipRequestTask implements Runnable {
    public void run() {
        Iterator<ItemFlipRequest> it = ItemFlipRequest.iterator();
        while (it.hasNext()) {
            ItemFlipRequest request = it.next();
            if (request.isExpired() || request.isInvalid())
                it.remove();
        }
    }
}


