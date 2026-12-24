package org.infusedpvp.armorsets.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;

public class WorldBorderPatchListener implements Listener {
  @EventHandler
  public void onPlayerTeleport(PlayerTeleportEvent event) {
    if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
      double x = event.getTo().getX();
      double z = event.getTo().getZ();
      double borderSize = event.getTo().getWorld().getWorldBorder().getSize() / 2.0D;
      double centerX = event.getTo().getWorld().getWorldBorder().getCenter().getX();
      double centerZ = event.getTo().getWorld().getWorldBorder().getCenter().getZ();
      if (Math.abs(x - centerX) > borderSize || Math.abs(z - centerZ) > borderSize) {
        event.setCancelled(true);
        event.getPlayer().sendMessage("You can't teleport outside the world border!");
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */