package org.infusedpvp.features.types.itemcf.data;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public class ItemFlipItem {
    public static ItemStack ACCEPT_BUTTON = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.RED.getWoolData()).name("&aAccept Wager").lore(" ", "&fClick me to accept", "&fthe wager.", " ");

    public static ItemStack ACCEPTED_BUTTON = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.GREEN.getWoolData()).name("&cModify Wager").lore(" ", "&fClick me to modify", "&fthe wager.", " ");
}


