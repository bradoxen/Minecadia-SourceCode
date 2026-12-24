package org.infusedpvp.inventorypets.items;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public class MaxedPetCandy {
  public static ItemStack getCandy() {
    ItemBuilder builder = new ItemBuilder(Material.INK_SACK).durability(6).name("&8» &c&lMaxed Pet Candy &8«").lore("", "&fThis candy can be used to level", "&fup a Pet by 100 levels.", "", "&7&oPlace this on a pet to level it up.", "");
    NBTItem item = new NBTItem(builder);
    item.setString("petItem", "maxedCandy");
    return item.getItem();
  }
  
  public static boolean isCandy(ItemStack itemStack) {
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.getString("petItem").equalsIgnoreCase("maxedCandy"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */