package org.infusedpvp.bins.listeners;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.bins.BinPlugin;

public class CollectionProfileListener implements Listener {
  private final BinPlugin plugin;
  
  public CollectionProfileListener(BinPlugin plugin) {
    this.plugin = plugin;
  }
  
  @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
  public void onJoin(PlayerJoinEvent event) {
    runAsync(() -> this.plugin.getBinManager().loadPlayerData(event.getPlayer()));
  }
  
  @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
  public void onKick(PlayerKickEvent event) {
    runAsync(() -> this.plugin.getBinManager().savePlayerData(event.getPlayer()));
  }
  
  @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
  public void onLeave(PlayerQuitEvent event) {
    runAsync(() -> this.plugin.getBinManager().savePlayerData(event.getPlayer()));
  }
  
  private void runAsync(Runnable runnable) {
    Bukkit.getScheduler().runTaskAsynchronously(this.plugin, runnable);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */