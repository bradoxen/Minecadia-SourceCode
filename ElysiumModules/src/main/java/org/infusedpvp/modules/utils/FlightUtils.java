package org.infusedpvp.modules.utils;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.ModulesPlugin;

public class FlightUtils {
  public static List<String> whitelist_worlds;
  
  public static boolean isInWhitelistedWorld(Player player) {
    return whitelist_worlds.contains(player.getWorld().getName());
  }
  
  public static void init() {
    whitelist_worlds = new ArrayList<>();
    whitelist_worlds.add("world");
    whitelist_worlds.add("world_nether");
    whitelist_worlds.add("world_arcade");
    whitelist_worlds.add("world_flat");
  }
  
  public static void updateFlight(Player player) {
    if (player == null)
      return; 
    World world = player.getWorld();
    if (!player.hasPermission("essentials.fly") || !whitelist_worlds.contains(world.getName().toLowerCase())) {
      player.setFlying(false);
      player.setAllowFlight(false);
      return;
    }
    if (ModulesPlugin.getInstance().getCombatManager().isInCombat(player)) {
      player.setFlying(false);
      player.setAllowFlight(false);
      return;
    } 
    Bukkit.getScheduler().runTaskLaterAsynchronously(ModulesPlugin.getInstance(), () -> player.setAllowFlight(true), 1L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */