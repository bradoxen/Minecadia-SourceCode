package org.infusedpvp.features.types.disguise.data;

import java.util.function.Function;

public class Timer {
    private int durationSeconds;

    private int originalSeconds;

    private Function<Integer, Boolean> updateCallback;

    private Runnable endCallback;

    public int getDurationSeconds() {
        return this.durationSeconds;
    }

    public int getOriginalSeconds() {
        return this.originalSeconds;
    }

    public Function<Integer, Boolean> getUpdateCallback() {
        return this.updateCallback;
    }

    public Runnable getEndCallback() {
        return this.endCallback;
    }

    public void start(int durationSeconds) {
        TimerSystem.unregisterTimer(this);
        int n = durationSeconds + 1;
        this.originalSeconds = n;
        this.durationSeconds = n;
        TimerSystem.registerTimer(this);
    }

    public void restart() {
        this.durationSeconds = this.originalSeconds;
    }

    public void end() {
        TimerSystem.unregisterTimer(this);
        if (this.endCallback != null)
            this.endCallback.run();
    }

    public void cancel() {
        TimerSystem.unregisterTimer(this);
    }

    public void onUpdate(Function<Integer, Boolean> callback) {
        this.updateCallback = callback;
    }

    public void onEnd(Runnable callback) {
        this.endCallback = callback;
    }

    public void update() {
        int durationSeconds = this.durationSeconds - 1;
        this.durationSeconds = durationSeconds;
        if (durationSeconds > 0) {
            if (this.updateCallback != null && this.updateCallback.apply(this.durationSeconds))
                end();
        } else {
            end();
        }
    }
}


