package org.infusedpvp.features.types.disguise.data;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.infusedpvp.commons.runnable.RunnableBuilder;

public class TimerSystem {
    private static final Queue<Timer> TIMERS = new ConcurrentLinkedQueue<>();

    static {
        RunnableBuilder.bind(() -> {
            for (Timer timer : TIMERS)
                timer.update();
        }).runSyncTimer(0L, 20L);
    }

    public static void registerTimer(Timer timer) {
        TIMERS.add(timer);
    }

    public static void unregisterTimer(Timer timer) {
        TIMERS.remove(timer);
    }
}


 