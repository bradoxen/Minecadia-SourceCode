package org.infusedpvp.factionextras.util.nms.access;

import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public interface NMSMagicItems {
    EntityType getSpawnerType(ItemStack paramItemStack);

    int getRemainingItemDurability(ItemStack paramItemStack);

    boolean setRemainingItemDurability(ItemStack paramItemStack, int paramInt);

    void setUnbreakable(ItemMeta paramItemMeta, boolean paramBoolean);

    default void setUnbreakable(ItemStack itemStack, boolean value) {
        if (itemStack == null || !itemStack.hasItemMeta())
            return;
        setUnbreakable(itemStack.getItemMeta(), value);
    }
}