package org.infusedpvp.factionextras.feature.chunkloader.struct;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.chunkloader.ChunkLoaderFeature;
import org.infusedpvp.features.FeatureManager;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class Chunkloader {

    private ChunkLoaderType type;
    private long lastTimeStarted;
    private Location location;
    private Chunk chunk;
    private UUID uuid;
    private boolean running;
    private Hologram hologram;
    private TextLine line;
    private long ALLOWED_TIME;

    public Chunkloader(Location location, ChunkLoaderType type) {
        this.location = location;
        this.type = type;
        chunk = location.getChunk();
        uuid = UUID.randomUUID();
        running = false;
        hologram = HologramsAPI.createHologram(FactionExtras.getInstance(), location.clone().add(0.5, 2.0, 0.5));
        setup();
        FeatureManager.getInstance().getByClass(ChunkLoaderFeature.class).getManager().getPlacedLoaders().put(this, location.getChunk());
    }

    public void activate() {
        lastTimeStarted = System.currentTimeMillis();
        ALLOWED_TIME = lastTimeStarted + TimeUnit.DAYS.toMillis(1);
        running = true;
        location.getChunk().load();
    }

    public boolean isRunning() {
        return running;
    }

    public void remove() {
        location.getBlock().setType(Material.AIR);
        running = false;
        line.removeLine();
        hologram.delete();
        location.getChunk().unload();
        FeatureManager.getInstance().getByClass(ChunkLoaderFeature.class).getManager().getPlacedLoaders().remove(this);
    }

    public void setup() {
        hologram.appendTextLine(StringUtil.color("&b&lChunk Loader"));
        line = hologram.appendTextLine(StringUtil.color("&7Time: " + (isRunning() ? TimeUtil.formatSeconds(lastTimeStarted - System.currentTimeMillis() / 1000) : "&cNone")));
    }

    public void updateHologram() {
        if(hologram == null || hologram.isDeleted()) {
            return;
        }
        line.setText(StringUtil.color("&7Time: " + (isRunning() ? TimeUtil.formatSeconds((ALLOWED_TIME - System.currentTimeMillis()) / 1000) : "&cNone")));
    }

}