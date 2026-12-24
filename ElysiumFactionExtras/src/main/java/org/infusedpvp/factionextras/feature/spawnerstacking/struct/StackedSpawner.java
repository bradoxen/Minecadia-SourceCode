package org.infusedpvp.factionextras.feature.spawnerstacking.struct;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;

import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
public class StackedSpawner {

    private EntityType spawnedType;
    private int stackSize;
    private Location location;
    private Block block;
    private int maxStackSize;
    private Hologram hologram;
    private TextLine line;
    private UUID uuid;

    public StackedSpawner(EntityType spawnedType, int stackSize, Location location, Block block, int maxStackSize) {
        this.spawnedType = spawnedType;
        this.stackSize = stackSize;
        this.location = location;
        this.block = block;
        this.maxStackSize = maxStackSize;
        this.uuid = UUID.randomUUID();
    }


    public boolean removeFromStack(int amount) {
        this.stackSize -= amount;
        return (this.stackSize <= 0);
    }

    public boolean canAddToStack(int addedAmount) {
        return (addedAmount + this.stackSize <= this.maxStackSize);
    }

    public void updateHologram() {
//        if (hologram == null) {
//            hologram = HologramsAPI.createHologram(FeaturesPlugin.getInstance(), location.clone().add(0.5, 1.5, 0.5));
//            line = hologram.appendTextLine(StringUtil.colorFormat("&5&l{0}x {1}", stackSize, spawnedType.toString().replace("_", " ")));
//            return;
//        }
//        line.setText(StringUtil.colorFormat("&5&l{0}x {1}", stackSize, spawnedType.toString().replace("_", " ")));
    }

    public boolean addToStack(int addedAmount) {
        if (!canAddToStack(addedAmount))
            return false;
        this.stackSize += addedAmount;
        return true;
    }

}