package org.infusedpvp.inventorypets.struct;

import java.util.Arrays;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

public enum PetTier {
  NONE("None", ChatColor.DARK_RED, DyeColor.GRAY.getData(), 0),
  COMMON("Common", ChatColor.GRAY, DyeColor.GRAY.getData(), 0),
  RARE("Rare", ChatColor.AQUA, DyeColor.CYAN.getData(), 2),
  MYTHIC("Mythic", ChatColor.YELLOW, DyeColor.YELLOW.getData(), 4),
  SEASONAL("Seasonal", ChatColor.RED, DyeColor.RED.getData(), 6),
  CURSED("Cursed", ChatColor.DARK_RED, DyeColor.RED.getData(), 8);
  
  private final String name;
  
  private final ChatColor color;
  
  private final short data;
  
  private final int slot;
  
  public String getName() {
    return this.name;
  }
  
  public ChatColor getColor() {
    return this.color;
  }
  
  public short getData() {
    return this.data;
  }
  
  public int getSlot() {
    return this.slot;
  }
  
  PetTier(String name, ChatColor color, short data, int slot) {
    this.name = name;
    this.color = color;
    this.data = data;
    this.slot = slot;
  }
  
  public static PetTier getByName(String name) {
    return Arrays.stream(values()).filter(petTier -> petTier.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
  }
  
  public String getDisplayName() {
    return this.color + this.name;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */