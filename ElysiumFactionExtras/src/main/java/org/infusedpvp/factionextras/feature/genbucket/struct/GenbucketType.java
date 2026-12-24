package org.infusedpvp.factionextras.feature.genbucket.struct;

import lombok.Getter;
import org.bukkit.Material;


@Getter
public enum GenbucketType {
    UNKNOWN("Unknown", "null", -1, -1, null, Material.BUCKET),
    HORIZONTAL_COBBLESTONE("Horizontal_Cobblestone", "&aHorizontal Cobblestone", 11, 200, Material.COBBLESTONE, Material.COBBLESTONE),
    COBBLESTONE("Cobblestone", "&aCobblestone", 10, 200, Material.COBBLESTONE, Material.COBBLESTONE),
    SAND("Sand", "&eSand", 13, 500, Material.SAND, Material.SAND),
    OBSIDIAN("Obsidian", "&dObsidian", 15, 1000, Material.OBSIDIAN, Material.OBSIDIAN),
    OBSIDIAN_HORIZONTAL("Horizontal_Obsidian", "&dHorizontal Obsidian", 16, 1000, Material.OBSIDIAN, Material.OBSIDIAN),
    NETHERRACK("Netherrack", "&cNetherrack", 21, 300, Material.NETHERRACK, Material.NETHERRACK),
    NETHERRACK_HORIZONTAL("Netherrack_Horizontal", "&cNetherrack Horizontal", 23, 300, Material.NETHERRACK, Material.NETHERRACK);

    private final String internalName;
    private final String friendlyName;
    private final int slot;
    private final int price;
    private final Material material;
    private final Material displayMaterial;

    GenbucketType(String internalName, String friendlyName, int slot, int price, Material material, Material displayMaterial) {
        this.internalName = internalName;
        this.friendlyName = friendlyName;
        this.slot = slot;
        this.price = price;
        this.material = material;
        this.displayMaterial = displayMaterial;
    }

}
