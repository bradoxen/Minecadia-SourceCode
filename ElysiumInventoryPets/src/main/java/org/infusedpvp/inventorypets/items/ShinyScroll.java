package org.infusedpvp.inventorypets.items;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public class ShinyScroll {
  public static ItemStack getScroll() {
    ItemBuilder builder = new ItemBuilder(Material.PAPER).name("&8» &6&lShiny Scroll &8«").lore("", "&fThis scroll can be applied to any pet", "&fand gives it a shiny appearance.", " ", "&7&oPlace this on a pet to make it shiny.", " ");
    NBTItem item = new NBTItem(builder);
    item.setString("petItem", "mutator");
    return item.getItem();
  }
  
  public static boolean isScroll(ItemStack itemStack) {
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.getString("petItem").equalsIgnoreCase("mutator"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */