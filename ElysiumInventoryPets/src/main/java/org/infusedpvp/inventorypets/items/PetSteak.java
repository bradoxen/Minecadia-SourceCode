package org.infusedpvp.inventorypets.items;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public class PetSteak {
  public static ItemStack getSteak() {
    ItemBuilder builder = new ItemBuilder(Material.COOKED_BEEF).name("&8» &e&lPet Steak &8«").lore("", "&fThis steak can be used to level", "&fafter it reaches &7[Level 100].", "&fOr to level up &4Cursed &fpets", "&fup to &7[Level 100].", "", "&7&oPlace this on a pet to level it up.", "");
    NBTItem item = new NBTItem(builder);
    item.setString("petItem", "steak");
    return item.getItem();
  }
  
  public static boolean isSteak(ItemStack itemStack) {
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.getString("petItem").equalsIgnoreCase("steak"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */