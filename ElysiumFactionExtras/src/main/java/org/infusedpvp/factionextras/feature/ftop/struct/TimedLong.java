package org.infusedpvp.factionextras.feature.ftop.struct;

import lombok.Getter;

import java.util.Objects;
@Getter
public class TimedLong implements Comparable<TimedLong> {
    private final long timePlacedMillis;
    private final long value;
    private long fullValueAtMillis;

    public TimedLong(long placedAt, long value, long delay) {
        this.timePlacedMillis = placedAt;
        this.value = value;
        if (delay <= 0L) {
            this.fullValueAtMillis = -1L;
        } else {
            this.fullValueAtMillis = this.timePlacedMillis + delay;
        }
    }


    public long getFullValueAtMillis() {
        return this.fullValueAtMillis;
    }

    private void setFullValueAtMillis() {
        this.fullValueAtMillis = -1L;
    }

    public double getCurrentValue() {
        if (getFullValueAtMillis() == -1L)
            return getValue();
        long totalTimeFrame = this.fullValueAtMillis - this.timePlacedMillis;
        long timeElapsed = System.currentTimeMillis() - this.timePlacedMillis;
        if (timeElapsed >= totalTimeFrame) {
            this.fullValueAtMillis = -1L;
            return getValue();
        }
        double percentage = timeElapsed / totalTimeFrame;
        if (percentage >= 0.999D) {
            setFullValueAtMillis();
            return getValue();
        }
        return getValue() * percentage;
    }

    public int compareTo(TimedLong o) {
        Double currentVal = o.getCurrentValue();
        Double thisVal = getCurrentValue();
        return thisVal.compareTo(currentVal);
    }

}
