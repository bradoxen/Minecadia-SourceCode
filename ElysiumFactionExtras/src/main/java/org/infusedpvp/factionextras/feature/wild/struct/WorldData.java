package org.infusedpvp.factionextras.feature.wild.struct;

import lombok.Getter;
import org.bukkit.World;
@Getter
public class WorldData {
    private final World world;

    private final int max;

    private final int min;

    private final int minDistanceFromClaims;

    public WorldData(World world, int max, int min, int minDistanceFromClaims) {
        this.world = world;
        this.max = max;
        this.min = min;
        this.minDistanceFromClaims = minDistanceFromClaims;
    }

}