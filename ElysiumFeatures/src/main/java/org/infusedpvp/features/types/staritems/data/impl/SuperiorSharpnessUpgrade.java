package org.infusedpvp.features.types.staritems.data.impl;

import java.util.Collections;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class SuperiorSharpnessUpgrade extends StarItem {
    public SuperiorSharpnessUpgrade() {
        super("Superior_Sharpness");
        setViewable(false);
    }

    public List<String> getBuffLore() {
        return Collections.singletonList("Upgrade any weapon to Sharpness VI");
    }

    public String getLore() {
        return "Hold the power of a higher sharpness than your opponents!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.INK_SACK).durability(1);
    }

    public MaterialList getApplyable() {
        return MaterialList.WEAPONS;
    }

    public String getDisplayName() {
        return "&c&lSuperior (&4&lSharpness VI&c&l) Upgrade";
    }
}


