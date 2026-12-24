package org.infusedpvp.factionextras.util;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class RandIntRange {
    private static final Random RANDOM = ThreadLocalRandom.current();

    private final int lower;

    private final int upper;

    public RandIntRange(int lower, int upper) {
        this.lower = lower;
        this.upper = upper;
    }

    public int getNext() {
        return RANDOM.nextInt(this.upper - this.lower + 1) + this.lower;
    }
}