package org.infusedpvp.modules.modules.types;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "PLAYER_COUNT")
public class PlayerCountModule extends Module implements Listener {
  public static int getHighest() {
    return highest;
  }
  
  private static int highest = ModulesPlugin.getInstance().getConfig().getInt("highest-count");
  
  @EventHandler(priority = EventPriority.LOW)
  public void onPlayerJoin(PlayerJoinEvent event) {
    Bukkit.getScheduler().runTaskAsynchronously(ModulesPlugin.getInstance(), () -> {
          int size = Bukkit.getOnlinePlayers().size();
          if (size > highest) {
            ModulesPlugin.getInstance().getConfig().set("highest-count", size);
            ModulesPlugin.getInstance().saveConfig();
            ModulesPlugin.getInstance().reloadConfig();
            highest = size;
          } 
        });
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */