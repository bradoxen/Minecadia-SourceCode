package org.infusedpvp.factionextras.feature.spawnerstacking.task;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.factionextras.feature.spawnerstacking.struct.StackedSpawner;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.factionextras.feature.spawnerstacking.struct.StackedSpawner;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

//public class SpawnerSaveTask extends BukkitRunnable {
//
//    private final SpawnerStackingFeature feature;
//
//    public SpawnerSaveTask(SpawnerStackingFeature feature) {
//        this.feature = feature;
//    }
//
//    @Override
//    public void run() {
//        for (StackedSpawner stackedSpawner : new LinkedList<>(feature.getManager().getToSync())) {
//            feature.getManager().saveData(stackedSpawner);
//        }
//        feature.getManager().getToSync().clear();
//    }
//}

public class SpawnerSaveTask extends BukkitRunnable {

    private final SpawnerStackingFeature feature;

    public SpawnerSaveTask(SpawnerStackingFeature feature) {
        this.feature = feature;
    }

    @Override
    public void run() {
        List<StackedSpawner> spawnersToSync = new ArrayList<>(feature.getManager().getToSync());
        Bukkit.getScheduler().runTaskAsynchronously(FactionExtras.getInstance(), () -> {
            for (StackedSpawner stackedSpawner : spawnersToSync) {
                feature.getManager().saveData(stackedSpawner);
            }
            // Clear the list on the main thread to ensure thread safety
            Bukkit.getScheduler().runTask(FactionExtras.getInstance(), () -> {
                feature.getManager().getToSync().clear();
            });
        });
    }
}
