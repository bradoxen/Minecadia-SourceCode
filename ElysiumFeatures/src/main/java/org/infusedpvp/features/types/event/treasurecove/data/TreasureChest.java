package org.infusedpvp.features.types.event.treasurecove.data;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;

public class TreasureChest {
    private final Location location;

    private final UUID uuid;

    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }

    public void setHologram(Hologram hologram) {
        this.hologram = hologram;
    }

    public void setFirstLine(TextLine firstLine) {
        this.firstLine = firstLine;
    }

    public void setSecondLine(TextLine secondLine) {
        this.secondLine = secondLine;
    }

    public void setChestStatus(ChestStatus chestStatus) {
        this.chestStatus = chestStatus;
    }

    public Location getLocation() {
        return this.location;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    private boolean claimed = false;

    private Hologram hologram;

    private TextLine firstLine;

    private TextLine secondLine;

    private ChestStatus chestStatus;

    public boolean isClaimed() {
        return this.claimed;
    }

    public Hologram getHologram() {
        return this.hologram;
    }

    public TextLine getFirstLine() {
        return this.firstLine;
    }

    public TextLine getSecondLine() {
        return this.secondLine;
    }

    public ChestStatus getChestStatus() {
        return this.chestStatus;
    }

    public TreasureChest(Location location) {
        this.location = location;
        this.uuid = UUID.randomUUID();
        this.chestStatus = ChestStatus.INACTIVE;
        this.hologram = HologramsAPI.createHologram(FeaturesPlugin.getInstance(), location.clone().add(0.5D, 2.0D, 0.5D));
        this.firstLine = this.hologram.appendTextLine(StringUtil.color("&d&lTreasure Chest"));
        this.hologram.appendTextLine("");
        this.secondLine = this.hologram.appendTextLine(StringUtil.color("&d&l • &fStatus: " + this.chestStatus.getDisplayName()));
    }
}


 