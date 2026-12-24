package org.infusedpvp.factionextras.feature.sandbot.struct;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;

import java.util.Set;

@Getter
@Setter
public class Sandbot {

    private volatile Set<Location> spawnLocations;
    private volatile Block mainBlock;
    private volatile Location location;
    private String id;
    private Material checkFor;
    private SandbotMode mode;
    private Hologram hologram;
    private boolean isOn;
    private int radius;
    private TextLine[] lines;

    public Sandbot(Location location, String id, SandbotMode mode) {
        this.location = location;
        this.id = id;
        this.mode = mode;
        this.isOn = false;
        this.radius = 8;
        this.mainBlock = location.getBlock();
        this.checkFor = Material.SANDSTONE;
        this.hologram = HologramsAPI.createHologram(FactionExtras.getInstance(), location.clone().add(0.5, 1.5, 0.5));
        lines = new TextLine[2];
        lines[0] = hologram.appendTextLine(StringUtil.color("&e&lSand Bot"));
        lines[1] = hologram.appendTextLine(StringUtil.color("&7Status: " + (isOn ? "&a&lEnabled" : "&c&lDisabled")));
    }

    public void placeSand() {

    }



}
