package org.infusedpvp.enchants.struct;

import java.text.DecimalFormat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.enchants.Enchants;

public class EnchantDebug {
  public static boolean ENABLED = false;
  
  private static void sendPlayersMessage(String msg) {
    if (!ENABLED)
      return; 
    for (Player player : Bukkit.getOnlinePlayers()) {
      if (!player.isOp())
        continue; 
      player.sendMessage(Enchants.prefix(msg));
    } 
  }
  
  public static void logHealthAdded(Player player, double damage, String source) {
    debug("&a" + player.getName() + " &7has healed&a " + formatNumber(damage) + " HP &7(" + source + ")");
  }
  
  public static void logHealthTaken(Player player, double damage, String source) {
    debug("&c" + player.getName() + " &7has lost &c " + formatNumber(damage) + " HP &7(" + source + ")");
  }
  
  public static void logDamageTaken(Player player, double damage, String source) {
    debug("&4" + player.getName() + " &7has taken&4 " + formatNumber(damage) + " DMG &7(" + source + ")");
  }
  
  public static void logDamageIncrease(Player player, double newDamage, String source) {
    debug("&c" + player.getName() + "'s &7incoming damage &cincreased &7to &f" + formatNumber(newDamage) + "DMG &7(" + source + ")");
  }
  
  public static void logDamageReduced(Player player, double newDamage, String source) {
    debug("&e" + player.getName() + "'s &7incoming damage &ereduced &7to &e" + formatNumber(newDamage) + "&7 (" + source + ")");
  }
  
  public static String formatNumber(Number num) {
    return new DecimalFormat("###.##").format(num);
  }
  
  public static void debug(String text) {
    sendPlayersMessage(text);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */