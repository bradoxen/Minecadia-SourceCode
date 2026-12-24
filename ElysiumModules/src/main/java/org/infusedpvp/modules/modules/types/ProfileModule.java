package org.infusedpvp.modules.modules.types;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "PROFILES")
public class ProfileModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onAsyncJoin(AsyncPlayerPreLoginEvent event) {
    ModulesPlugin.getInstance().getProfileManager().loadProfile(event.getUniqueId());
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (player.hasMetadata("NPC"))
      return;
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onKick(PlayerKickEvent event) {
    Player player = event.getPlayer();
    ModulesPlugin.getInstance().getProfileManager().removeProfile(player);
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onLeave(PlayerQuitEvent event) {
    Player player = event.getPlayer();
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile == null)
      return; 
    profile.setPlayTime(System.currentTimeMillis() - profile.getPlayTime());
    ModulesPlugin.getInstance().getProfileManager().removeProfile(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */