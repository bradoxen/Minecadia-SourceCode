package org.infusedpvp.factionextras.feature.ftop.api;

import org.bukkit.Location;
import org.bukkit.block.CreatureSpawner;

public class DefaultSpawnerProvider implements IStackedSpawnerProvider {
    public int getStackSize(Location location) {
        return 1;
    }

    public int getStackSize(CreatureSpawner creatureSpawner) {
        return 1;
    }
}