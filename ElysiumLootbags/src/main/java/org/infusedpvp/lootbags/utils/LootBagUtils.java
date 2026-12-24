package org.infusedpvp.lootbags.utils;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.HalfType;
import org.infusedpvp.lootbags.struct.LootBag;

public class LootBagUtils {
  public static boolean isLootBag(ItemStack item) {
    if (item == null || item.getType().equals(Material.AIR))
      return false;

    return new NBTItem(item).hasKey("lootBagType");
  }
  
  public static LootBag getLootBag(ItemStack item) {
    if (!isLootBag(item))
      return null;

    return LootBagPlugin.getInstance().getManager().getByName(new NBTItem(item).getString("lootBagType"));
  }
  
  public static boolean isHalf(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType().equals(Material.AIR))
      return false;

    return new NBTItem(itemStack).hasKey("halfType");
  }
  
  public static HalfType getHalfType(ItemStack item) {
    if (!isHalf(item))
      return null;

    return HalfType.valueOf(new NBTItem(item).getString("halfType"));
  }
  
  public static LootBag getHalfLootBox(ItemStack item) {
    if (!isHalf(item))
      return null;

    return LootBagPlugin.getInstance().getManager().getByName(new NBTItem(item).getString("halfLootBag"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */