package org.infusedpvp.revives.listeners;

import java.beans.ConstructorProperties;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.revives.RevivePlugin;

public class ProfileListener implements Listener {
   private RevivePlugin plugin;

   @EventHandler(
      priority = EventPriority.LOW,
      ignoreCancelled = true
   )
   public void onJoin(PlayerJoinEvent event) {
      this.runAsync(() -> {
         this.plugin.getReviveManager().loadPlayerData(event.getPlayer(), (collectionItems) -> {
         });
      });
   }

   @EventHandler(
      priority = EventPriority.LOW,
      ignoreCancelled = true
   )
   public void onKick(PlayerKickEvent event) {
      this.runAsync(() -> {
         this.plugin.getReviveManager().savePlayerData(event.getPlayer());
      });
   }

   @EventHandler(
      priority = EventPriority.LOW,
      ignoreCancelled = true
   )
   public void onLeave(PlayerQuitEvent event) {
      this.runAsync(() -> {
         this.plugin.getReviveManager().savePlayerData(event.getPlayer());
      });
   }

   private void runAsync(Runnable runnable) {
      Bukkit.getScheduler().runTaskAsynchronously(this.plugin, runnable);
   }

   @ConstructorProperties({"plugin"})
   public ProfileListener(RevivePlugin plugin) {
      this.plugin = plugin;
   }
}
