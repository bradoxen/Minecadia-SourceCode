package org.infusedpvp.features.types.clickitems;

import com.infusedpvp.commons.nbt.NBTItem;

import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;

public abstract class ClickItem {
    public abstract String getName();

    public abstract ItemStack createItem();

    public abstract boolean onClick(Player paramPlayer, ItemStack paramItemStack, Action paramAction);

    public boolean remove() {
        return true;
    }

    public ItemStack getItem() {
        NBTItem item = new NBTItem(createItem());
        item.setString("clickItem", getName().toLowerCase());
        if (getName().equals("death_note"))
            item.setString("antiDupeUUID", String.valueOf(UUID.randomUUID()));
        return item.getItem();
    }
}


