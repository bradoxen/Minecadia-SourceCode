package org.infusedpvp.enchants.struct;

import java.util.Arrays;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

public enum Rarity {
  COMMON("Common", ChatColor.GRAY, ChatColor.GRAY, DyeColor.GRAY, 0, 10, 1),
  RARE("Rare", ChatColor.AQUA, ChatColor.AQUA, DyeColor.LIGHT_BLUE, 0, 11, 3),
  MYTHIC("Mythic", ChatColor.YELLOW, ChatColor.YELLOW, DyeColor.YELLOW, 0, 12, 5),
  LEGENDARY("Legendary", ChatColor.GOLD, ChatColor.GOLD, DyeColor.ORANGE, 0, 13, 7),
  SOUL("Soul", ChatColor.RED, ChatColor.RED, DyeColor.RED, 75000, 14, 11),
  HEROIC("Heroic", ChatColor.LIGHT_PURPLE, ChatColor.LIGHT_PURPLE, DyeColor.PINK, 0, 0, 13),
  EXPEDITION("Expedition", ChatColor.DARK_PURPLE, ChatColor.DARK_PURPLE, DyeColor.PURPLE, 100000, 15, 15),
  CURSED("Cursed", ChatColor.DARK_RED, ChatColor.DARK_RED, DyeColor.RED, 0, 0, 22);
  
  private final String name;
  
  private final ChatColor color;
  
  private final ChatColor secondaryColor;
  
  private final int enchantCost;
  
  private final DyeColor wool;
  
  private final int slotPosition;
  
  private final int slotPosition2;
  
  Rarity(String name, ChatColor color, ChatColor secondaryColor, DyeColor wool, int enchantCost, int slotPosition, int slotPosition2) {
    this.name = name;
    this.color = color;
    this.secondaryColor = secondaryColor;
    this.wool = wool;
    this.enchantCost = enchantCost;
    this.slotPosition = slotPosition;
    this.slotPosition2 = slotPosition2;
  }
  
  public static Rarity getByName(String name) {
    return Arrays.stream(values()).filter(rarity -> rarity.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
  }
  
  public String getName() {
    return this.name;
  }
  
  public ChatColor getColor() {
    return this.color;
  }
  
  public ChatColor getSecondaryColor() {
    return this.secondaryColor;
  }
  
  public DyeColor getWool() {
    return this.wool;
  }
  
  public int getEnchantCost() {
    return this.enchantCost;
  }
  
  public int getSlotPosition() {
    return this.slotPosition;
  }
  
  public int getSlotPosition2() {
    return this.slotPosition2;
  }
  
  public String getDisplayName() {
    return this.color + ChatColor.BOLD.toString() + this.name;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */