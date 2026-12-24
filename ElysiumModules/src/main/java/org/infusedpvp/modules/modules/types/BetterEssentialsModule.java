package org.infusedpvp.modules.modules.types;

import java.util.Iterator;
import net.ess3.api.events.NickChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatTabCompleteEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "BETTER_ESSENTIALS")
public class BetterEssentialsModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
  public void onPickup(PlayerPickupItemEvent event) {
    Player player = event.getPlayer();
    if (player.hasMetadata("vanish"))
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onNickChangeEvent(NickChangeEvent event) {
    if (event.getValue() != null && event.getValue().length() < 3 && !event.getController().getBase().isOp()) {
      event.setCancelled(true);
      event.getController().sendMessage(ChatColor.RED + "Error: " + ChatColor.DARK_RED + "That nickname is too short.");
    } 
  }
  
  @EventHandler
  public void onPlayerChatTabCompleteEvent(PlayerChatTabCompleteEvent e) {
    Player player = e.getPlayer();
    if (player == null || !player.hasPermission("infused.admin")) {
      Iterator<String> iterator = e.getTabCompletions().iterator();
      while (iterator.hasNext()) {
        String s = iterator.next();
        Player target = Bukkit.getPlayer(s);
        if (target == null || !target.hasPermission("infused.admin") || target.hasMetadata("vanish"))
          iterator.remove(); 
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */