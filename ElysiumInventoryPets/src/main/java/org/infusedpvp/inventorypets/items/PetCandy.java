package org.infusedpvp.inventorypets.items;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public class PetCandy {
  public static ItemStack getCandy() {
    ItemBuilder builder = new ItemBuilder(Material.INK_SACK).durability(6).name("&8» &a&lPet Candy &8«").lore("", "&fThis candy can be used to level", "&fup a Pet by 1 level.", "", "&7&oPlace this on a pet to level it up.", "");
    NBTItem item = new NBTItem(builder);
    item.setString("petItem", "candy");
    return item.getItem();
  }
  
  public static boolean isCandy(ItemStack itemStack) {
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.getString("petItem").equalsIgnoreCase("candy"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */