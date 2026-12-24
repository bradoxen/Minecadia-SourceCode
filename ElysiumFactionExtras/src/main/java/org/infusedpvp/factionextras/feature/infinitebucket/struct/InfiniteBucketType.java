package org.infusedpvp.factionextras.feature.infinitebucket.struct;

import lombok.Getter;
import org.bukkit.Material;

@Getter
public enum InfiniteBucketType {
    UNKNOWN("Unknown", "null", -1, -1, Material.BUCKET),
    WATER("Infinite_Water", "&bWater", 12, 50, Material.WATER_BUCKET),
    LAVA("Infinite_Lava", "&cLava", 14, 25, Material.LAVA_BUCKET);

    private final String internalName;
    private final String friendlyName;
    private final int slot;
    private final int price;
    private final Material material;

    InfiniteBucketType(String internalName, String friendlyName, int slot, int price, Material material) {
        this.internalName = internalName;
        this.friendlyName = friendlyName;
        this.slot = slot;
        this.price = price;
        this.material = material;
    }

}