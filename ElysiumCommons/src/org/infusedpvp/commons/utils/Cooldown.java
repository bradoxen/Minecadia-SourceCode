package org.infusedpvp.commons.utils;

import java.util.concurrent.TimeUnit;

public class Cooldown {
    private final long time;
    private long startTime;

    public Cooldown(long seconds) {
        this.time = seconds * 1000L;
        this.startTime = System.currentTimeMillis();
    }

    public long getTime() {
        return this.time;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public long getTimeSinceStart() {
        return System.currentTimeMillis() - this.startTime;
    }

    public long getRemainingTime() {
        return this.time - this.getTimeSinceStart();
    }

    public long getRemainingTime(TimeUnit timeUnit) {
        return timeUnit.convert(this.getRemainingTime(), TimeUnit.MILLISECONDS);
    }

    public boolean isOver() {
        return this.startTime == 0L || this.getRemainingTime() < 0L;
    }

    public void restart() {
        this.startTime = System.currentTimeMillis();
    }

    public void stop() {
        this.startTime = 0L;
    }

    public String getFormattedTime() {
        String time = TimeUnits.convertMillisToString(this.getRemainingTime(), true);
        return time.equals("") ? "0 seconds" : time;
    }
}
