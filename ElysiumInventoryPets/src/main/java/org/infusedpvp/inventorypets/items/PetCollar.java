package org.infusedpvp.inventorypets.items;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;

public class PetCollar {
  public static ItemStack getCollar() {
    ItemBuilder builder = new ItemBuilder(Material.LEASH).name("&8» &6&lPet Collar &8«").lore("", "&fThis collar can be placed to any pet", "&fand gives a 100% chance of not losing", "&fyour precious pet on death.", "", "&7&oPlace this on a pet to protect it.", "");
    NBTItem item = new NBTItem(builder);
    item.setString("petItem", "collar");
    return item.getItem();
  }
  
  public static boolean isCollar(ItemStack itemStack) {
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.getString("petItem").equalsIgnoreCase("collar"));
  }
  
  public static boolean hasCollar(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    return (itemMeta != null && itemMeta.hasLore() && itemMeta.getLore().stream().anyMatch(line -> line.equals(StringUtil.color("&f&lPROTECTED (&6&l*COLLAR*&f&l)"))));
  }
  
  public static void applyToItem(ItemStack itemStack) {
    ItemMeta meta = itemStack.getItemMeta();
    List<String> lore = meta.getLore();
    lore.add(StringUtil.color("&f&lPROTECTED (&6&l*COLLAR*&f&l)"));
    meta.setLore(lore);
    itemStack.setItemMeta(meta);
  }
  
  public static void removeFromItem(ItemStack itemStack) {
    ItemMeta meta = itemStack.getItemMeta();
    List<String> lore = meta.getLore();
    lore.remove(StringUtil.color("&f&lPROTECTED (&6&l*COLLAR*&f&l)"));
    meta.setLore(lore);
    itemStack.setItemMeta(meta);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */