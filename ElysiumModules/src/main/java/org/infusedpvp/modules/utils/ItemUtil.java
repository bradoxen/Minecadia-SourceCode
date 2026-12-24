package org.infusedpvp.modules.utils;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;

public class ItemUtil {
  public static String getDisplayName(ItemStack itemStack) {
    return itemStack.hasItemMeta() ? (
      itemStack.getItemMeta().hasDisplayName() ? 
      itemStack.getItemMeta().getDisplayName() : 
      itemStack.getType().name().replace("_", " ")) : 
      itemStack.getType().name().replace("_", " ");
  }
  
  public static String getXPBar(int xp, int maxXp, int count) {
    return getXPBar(xp, maxXp, count, ChatColor.RED, ChatColor.GREEN);
  }
  
  public static String getXPBar(int xp, int maxXp, int count, ChatColor notCompletedColor, ChatColor completedColor) {
    return getXPBar(xp, maxXp, count, ChatColor.RED, ChatColor.GREEN, ':');
  }
  
  public static String getXPBar(int xp, int maxXp, int count, ChatColor notCompletedColor, ChatColor completedColor, char symbol) {
    float percent = xp / maxXp;
    int progressBars = (int)(count * percent);
    int leftOver = count - progressBars;
    StringBuilder sb = new StringBuilder();
    sb.append(completedColor);
    for (int j = 0; j < progressBars; j++)
      sb.append(symbol); 
    sb.append(notCompletedColor);
    for (int i = 0; i < leftOver; i++)
      sb.append(symbol); 
    return sb.toString();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */