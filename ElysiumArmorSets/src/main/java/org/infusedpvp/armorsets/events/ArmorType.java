package org.infusedpvp.armorsets.events;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum ArmorType {
  HELMET(5),
  CHESTPLATE(6),
  LEGGINGS(7),
  BOOTS(8);
  
  private final int slot;
  
  ArmorType(int slot) {
    this.slot = slot;
  }
  
  public static ArmorType matchType(ItemStack itemStack) {
    if (itemStack != null && !itemStack.getType().equals(Material.AIR)) {
      String type = itemStack.getType().name();
      if (!type.endsWith("_HELMET") && !type.endsWith("_SKULL")) {
        if (type.endsWith("_CHESTPLATE"))
          return CHESTPLATE; 
        if (type.endsWith("_LEGGINGS"))
          return LEGGINGS; 
        return type.endsWith("_BOOTS") ? BOOTS : null;
      } 
      return HELMET;
    } 
    return null;
  }
  
  public int getSlot() {
    return this.slot;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */