package org.infusedpvp.factionextras.feature.chunkbusterold;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.chunkbusterold.command.ChunkBusterCommand;
import org.infusedpvp.factionextras.feature.chunkbusterold.listener.ChunkbusterListener;
import org.infusedpvp.factionextras.feature.chunkbusterold.manager.ChunkbusterManager;
import org.infusedpvp.features.Feature;

public class ChunkbusterFeature extends Feature {

    @Getter
    private ChunkbusterManager manager;

    public ChunkbusterFeature() {
        super("Chunkbusters", "&c&lChunkbuster &8➼ &7");
    }

    @Override
    public void onEnable() {
        manager = new ChunkbusterManager(this);
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new ChunkBusterCommand(this));
        Bukkit.getPluginManager().registerEvents(new ChunkbusterListener(this), FactionExtras.getInstance());
    }

    @Override
    public void onDisable() {
        for (BukkitTask task : manager.getChunkTasks()) {
            task.cancel();
        }
    }
}
