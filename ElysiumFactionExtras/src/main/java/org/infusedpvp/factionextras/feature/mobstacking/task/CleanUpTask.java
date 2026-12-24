package org.infusedpvp.factionextras.feature.mobstacking.task;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.factionextras.feature.mobstacking.MobStackingFeature;
import org.infusedpvp.factionextras.feature.mobstacking.MobStackingFeature;

import java.util.Arrays;

@Getter
public class CleanUpTask extends BukkitRunnable {

    private final MobStackingFeature feature;
    private final int cleanUpTime;
    private final int[] warn = {60, 30, 15, 5, 3, 2, 1};
    private int currentTick;

    public CleanUpTask(MobStackingFeature feature, int cleanUpTime) {
        this.feature = feature;
        this.cleanUpTime = cleanUpTime;
        currentTick = cleanUpTime;
    }

    @Override
    public void run() {

        if (currentTick <= 0) {
            Bukkit.broadcastMessage(feature.prefix("&7A total of &e{0}&7 stacked mobs have been removed!", feature.getManager().getIntStackMap().size()));
            feature.getManager().killAll();
            currentTick = cleanUpTime;
            return;
        }
   
        if (Arrays.stream(warn).anyMatch(tick -> tick == currentTick)) {
            sendMessage(currentTick);
        }
        currentTick--;
    }

    private void sendMessage(int cleanUpTime) {
        Bukkit.broadcastMessage(feature.prefix("&7All stacked mobs will be clearing in &e{0}&7 seconds!", cleanUpTime));
    }
}
