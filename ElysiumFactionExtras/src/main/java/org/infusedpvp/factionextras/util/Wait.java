package org.infusedpvp.factionextras.util;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.FactionExtras;

public class Wait {
    public static void waitAsync(Runnable run) {
        (new BukkitRunnable() {
            public void run() {
                run.run();
            }
        }).runTaskAsynchronously(FactionExtras.getInstance());
    }

    public static void wait(Runnable run) {
        (new BukkitRunnable() {
            public void run() {
                run.run();
            }
        }).runTask(FactionExtras.getInstance());
    }

    public static void until(int ticksToWait, Runnable run) {
        Bukkit.getScheduler().runTaskLater(FactionExtras.getInstance(), run, ticksToWait);
    }
}