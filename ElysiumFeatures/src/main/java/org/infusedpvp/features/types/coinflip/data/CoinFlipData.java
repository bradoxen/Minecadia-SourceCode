package org.infusedpvp.features.types.coinflip.data;

import java.util.concurrent.atomic.AtomicInteger;

public class CoinFlipData {
    private AtomicInteger won;

    private AtomicInteger lost;

    public void setWon(AtomicInteger won) {
        this.won = won;
    }

    public void setLost(AtomicInteger lost) {
        this.lost = lost;
    }

    public AtomicInteger getWon() {
        return this.won;
    }

    public AtomicInteger getLost() {
        return this.lost;
    }

    public CoinFlipData(int won, int lost) {
        this.won = new AtomicInteger(won);
        this.lost = new AtomicInteger(lost);
    }

    public double getRatio() {
        if (this.lost.get() == 0)
            return this.won.get();
        return this.won.get() / this.lost.doubleValue();
    }

    public boolean isEmpty() {
        return (this.won.get() <= 0 && this.lost.get() <= 0);
    }
}


 