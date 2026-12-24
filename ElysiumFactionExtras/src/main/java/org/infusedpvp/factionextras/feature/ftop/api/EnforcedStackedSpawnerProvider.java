package org.infusedpvp.factionextras.feature.ftop.api;

import org.bukkit.Location;
import org.bukkit.block.CreatureSpawner;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.features.FeatureManager;

public class EnforcedStackedSpawnerProvider implements IStackedSpawnerProvider {
    private static final SpawnerStackingFeature feature = FeatureManager.getInstance().getByClass(SpawnerStackingFeature.class);

    public int getStackSize(Location location) {
        return feature.getManager().isStackedSpawner(location) ? feature.getManager().getStackedSpawner(location).getStackSize() : 1;
    }

    public int getStackSize(CreatureSpawner creatureSpawner) {
        return feature.getManager().isStackedSpawner(creatureSpawner) ? feature.getManager().getStackedSpawner(creatureSpawner).getStackSize() : 1;
    }
}