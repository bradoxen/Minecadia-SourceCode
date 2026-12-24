package org.infusedpvp.factionextras.feature.chunkloader.task;

import org.bukkit.Chunk;
import org.infusedpvp.factionextras.feature.chunkloader.ChunkLoaderFeature;
import org.infusedpvp.factionextras.feature.chunkloader.struct.Chunkloader;

import java.util.Map;

public class ChunkLoaderTask implements Runnable {

    private final ChunkLoaderFeature feature;

    public ChunkLoaderTask(ChunkLoaderFeature feature) {
        this.feature = feature;
    }

    @Override
    public void run() {
        for (Map.Entry<Chunkloader, Chunk> entry : feature.getManager().getPlacedLoaders().entrySet()) {
            if (entry.getKey().isRunning()) {
                entry.getKey().updateHologram();
            }
        }
    }
}