package org.infusedpvp.features.types.event.treasurecove.task;

import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.features.types.event.treasurecove.TreasureCoveFeature;
import org.infusedpvp.features.types.event.treasurecove.TreasureCoveManager;

public class TreasureCoveTask extends BukkitRunnable {
    private final TreasureCoveManager treasureCoveManager;

    private final TreasureCoveFeature treasureCoveFeature;

    private boolean shouldSendMessage = true;

    private long lastMessageTimeMillis = 0L;

    public TreasureCoveTask(TreasureCoveManager treasureCoveManager, TreasureCoveFeature treasureCoveFeature) {
        this.treasureCoveManager = treasureCoveManager;
        this.treasureCoveFeature = treasureCoveFeature;
    }

    public void run() {
        long interval;
        if (this.treasureCoveManager.isRunning())
            return;
        long currentTimeMillis = System.currentTimeMillis();
        long timeUntilStartMillis = this.treasureCoveManager.getTimeTillTreasureCove();
        if (timeUntilStartMillis < 0L) {
            this.treasureCoveManager.startTreasureCove();
            return;
        }
        long totalMinutes = TimeUnit.MILLISECONDS.toMinutes(timeUntilStartMillis);
        if (totalMinutes > 20L) {
            interval = 10L;
        } else {
            interval = 5L;
        }
        if (this.shouldSendMessage || hasIntervalPassed(currentTimeMillis, interval)) {
            this.lastMessageTimeMillis = currentTimeMillis;
            this.shouldSendMessage = false;
            Bukkit.broadcastMessage(this.treasureCoveFeature.prefix("All Chests will refill in &d{0}&7!", this.treasureCoveManager.getTimeUntilTreasureCoveFormatted()));
        }
        if (hasIntervalPassed(currentTimeMillis, interval))
            this.shouldSendMessage = true;
    }

    private boolean hasIntervalPassed(long currentTimeMillis, long intervalMinutes) {
        return (currentTimeMillis - this.lastMessageTimeMillis >= TimeUnit.MINUTES.toMillis(intervalMinutes));
    }
}


 