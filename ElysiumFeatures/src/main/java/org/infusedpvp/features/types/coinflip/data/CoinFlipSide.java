package org.infusedpvp.features.types.coinflip.data;

import org.bukkit.Material;

public enum CoinFlipSide {
    HEADS("Heads", "H", Material.DIAMOND),
    TAILS("Tails", "T", Material.EMERALD);

    CoinFlipSide(String friendlyName, String abbreviation, Material material) {
        this.friendlyName = friendlyName;
        this.abbreviation = abbreviation;
        this.material = material;
    }

    private final String friendlyName;

    private final String abbreviation;

    private final Material material;

    public String getFriendlyName() {
        return this.friendlyName;
    }

    public String getAbbreviation() {
        return this.abbreviation;
    }

    public Material getMaterial() {
        return this.material;
    }

    public CoinFlipSide getOpposite() {
        return (this == HEADS) ? TAILS : HEADS;
    }
}


