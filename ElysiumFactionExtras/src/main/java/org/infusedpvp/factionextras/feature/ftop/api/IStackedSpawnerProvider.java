package org.infusedpvp.factionextras.feature.ftop.api;

import org.bukkit.Location;
import org.bukkit.block.CreatureSpawner;

public interface IStackedSpawnerProvider {
    int getStackSize(Location paramLocation);

    int getStackSize(CreatureSpawner paramCreatureSpawner);
}