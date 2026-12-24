package org.infusedpvp.modules.utils;

import java.util.Arrays;
import java.util.List;
import org.bukkit.ChatColor;

public class WoolUtil {
  private static final List<ChatColor> woolColors = Arrays.asList(ChatColor.WHITE, ChatColor.GOLD, ChatColor.LIGHT_PURPLE, ChatColor.AQUA, ChatColor.YELLOW, ChatColor.GREEN, ChatColor.LIGHT_PURPLE, ChatColor.DARK_GRAY, ChatColor.GRAY, ChatColor.DARK_AQUA, ChatColor.DARK_PURPLE, ChatColor.BLUE, ChatColor.RESET, ChatColor.DARK_GREEN, ChatColor.RED, ChatColor.BLACK);
  
  public static int convertChatColorToWoolData(String color) {
    if (color.isEmpty())
      return 0; 
    String value = color.replace(String.valueOf('§'), "").replace("&", "").replace("o", "").replace("l", "").replace("k", "");
    return convertChatColorToWoolData(ChatColor.getByChar(value));
  }
  
  public static int convertChatColorToWoolData(ChatColor color) {
    ChatColor value = color;
    if (value == ChatColor.DARK_RED)
      value = ChatColor.RED; 
    if (value == ChatColor.DARK_BLUE)
      value = ChatColor.BLUE; 
    return woolColors.indexOf(value);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */