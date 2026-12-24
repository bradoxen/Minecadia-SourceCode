
package org.infusedpvp.commons.cooldown;

public class AdvancedCooldown {
    private long start = System.currentTimeMillis();
    private long expire;
    private boolean notified;

    public AdvancedCooldown(long duration) {
        this.expire = this.start + duration;
        if (duration == 0L) {
            this.notified = true;
        }

    }

    public long getStart() {
        return this.start;
    }

    public void setStart(long start) {
        this.start = start;
    }

    public long getExpire() {
        return this.expire;
    }

    public void setExpire(long expire) {
        this.expire = expire;
    }

    public boolean isNotified() {
        return this.notified;
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    public long getPassed() {
        return System.currentTimeMillis() - this.start;
    }

    public long getRemaining() {
        return this.expire - System.currentTimeMillis();
    }

    public boolean hasExpired() {
        return System.currentTimeMillis() - this.expire >= 0L;
    }
}
