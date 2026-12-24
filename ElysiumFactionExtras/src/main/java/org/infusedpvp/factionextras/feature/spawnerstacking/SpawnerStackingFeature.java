package org.infusedpvp.factionextras.feature.spawnerstacking;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.spawnerstacking.config.SpawnerStacksConfig;
import org.infusedpvp.factionextras.feature.spawnerstacking.listener.SpawnerStackerListener;
import org.infusedpvp.factionextras.feature.spawnerstacking.manager.SpawnerStackingManager;
import org.infusedpvp.factionextras.feature.spawnerstacking.task.SpawnerSaveTask;
import org.infusedpvp.features.Feature;

@Getter
public class SpawnerStackingFeature extends Feature {

    private SpawnerStackingManager manager;
    private SpawnerStacksConfig spawnerStacksConfig;

    public SpawnerStackingFeature() {
        super("Spawner_Stacking", "&b&lSpawner Stacker &8➼ &7");
    }

    @Override
    public void onEnable() {
        this.manager = new SpawnerStackingManager(this);
        this.spawnerStacksConfig = new SpawnerStacksConfig();
        Bukkit.getPluginManager().registerEvents(new SpawnerStackerListener(this), FactionExtras.getInstance());
        (new SpawnerSaveTask(this)).runTaskTimerAsynchronously(FactionExtras.getInstance(), 0L, 300 * 20L);
        manager.loadData();
    }

    @Override
    public void onDisable() {
        manager.disable();
    }
}
