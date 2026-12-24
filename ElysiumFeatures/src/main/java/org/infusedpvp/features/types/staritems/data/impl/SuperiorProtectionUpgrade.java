package org.infusedpvp.features.types.staritems.data.impl;

import java.util.Collections;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class SuperiorProtectionUpgrade extends StarItem {
    public SuperiorProtectionUpgrade() {
        super("Superior_Protection");
        setViewable(false);
    }

    public List<String> getBuffLore() {
        return Collections.singletonList("Upgrade a piece of armor to Protection V");
    }

    public String getLore() {
        return "Hold the power of a higher protection than your opponents!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.INK_SACK).durability(11);
    }

    public MaterialList getApplyable() {
        return MaterialList.ARMOR;
    }

    public String getDisplayName() {
        return "&6&lSuperior (&b&lProtection V&6&l) Upgrade";
    }
}


