package org.infusedpvp.armorsets.struct.heroic;

import java.util.Arrays;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;

public enum HeroicArmorColor {
  RED(ChatColor.RED, Color.fromRGB(255, 38, 38)),
  DARK_RED(ChatColor.DARK_RED, Color.fromRGB(252, 0, 0)),
  AQUA(ChatColor.AQUA, Color.fromRGB(0, 244, 252)),
  DARK_AQUA(ChatColor.DARK_AQUA, DyeColor.CYAN.getColor()),
  BLACK(ChatColor.BLACK, DyeColor.BLACK.getColor()),
  BLUE(ChatColor.BLUE, DyeColor.LIGHT_BLUE.getColor()),
  DARK_BLUE(ChatColor.DARK_BLUE, DyeColor.BLUE.getColor()),
  GRAY(ChatColor.GRAY, DyeColor.SILVER.getColor()),
  DARK_GRAY(ChatColor.DARK_GRAY, DyeColor.GRAY.getColor()),
  GREEN(ChatColor.GREEN, Color.fromRGB(98, 255, 0)),
  DARK_GREEN(ChatColor.DARK_GREEN, DyeColor.GREEN.getColor()),
  GOLD(ChatColor.GOLD, DyeColor.ORANGE.getColor()),
  PINK(ChatColor.LIGHT_PURPLE, Color.fromRGB(255, 0, 217)),
  PURPLE(ChatColor.DARK_PURPLE, Color.fromRGB(191, 0, 255)),
  YELLOW(ChatColor.YELLOW, DyeColor.YELLOW.getColor()),
  WHITE(ChatColor.WHITE, Color.fromRGB(255, 255, 255)),
  RESET(ChatColor.RESET, Color.fromRGB(255, 255, 255));
  
  private final ChatColor chatColor;
  
  private final Color armorColor;
  
  public ChatColor getChatColor() {
    return this.chatColor;
  }
  
  public Color getArmorColor() {
    return this.armorColor;
  }
  
  HeroicArmorColor(ChatColor chatColor, Color armorColor) {
    this.chatColor = chatColor;
    this.armorColor = armorColor;
  }
  
  public static HeroicArmorColor fromChatColor(ChatColor color) {
    return Arrays.stream(values())
      .filter(heroicArmorColor -> (heroicArmorColor.chatColor == color))
      .findFirst()
      .orElse(RED);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */