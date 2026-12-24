package org.infusedpvp.modules.modules.types;

import com.github.sirblobman.combatlogx.api.event.PlayerReTagEvent;
import com.github.sirblobman.combatlogx.api.event.PlayerTagEvent;
import com.github.sirblobman.combatlogx.api.event.PlayerUntagEvent;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.utils.FlightUtils;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "FLIGHT")
public class FlightModule extends Module implements Listener {
  @EventHandler(ignoreCancelled = true)
  public void onPlayerJoin(PlayerJoinEvent event) {
    FlightUtils.updateFlight(event.getPlayer());
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onPlayerRespawn(PlayerRespawnEvent event) {
    FlightUtils.updateFlight(event.getPlayer());
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onPlayerTeleport(PlayerTeleportEvent event) {
    Player player = event.getPlayer();
    Location from = event.getFrom();
    Location to = event.getTo();
    if (event.getCause() != PlayerTeleportEvent.TeleportCause.COMMAND || 
      from.getChunk() == to.getChunk() || 
      Math.abs(to.getX()) > 200.0D || Math.abs(to.getZ()) > 200.0D)
      return; 
    FlightUtils.updateFlight(player);
  }
  
  @EventHandler
  public void onMove(PlayerMoveEvent event) {
    Player player = event.getPlayer();
    if (event.getTo().getY() > 280.0D && !player.isOp()) {
      Location updateY = event.getTo().clone();
      updateY.setY(280.0D);

      player.teleport(updateY);

      event.getPlayer().sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot fly past Y: 280!"));
    } 
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onWorldChange(PlayerChangedWorldEvent event) {
    FlightUtils.updateFlight(event.getPlayer());
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onGameModeSwitch(PlayerGameModeChangeEvent event) {
    GameMode newGameMode = event.getNewGameMode();
    if (newGameMode == GameMode.SURVIVAL)
      FlightUtils.updateFlight(event.getPlayer()); 
  }
  
  @EventHandler
  public void onFlight(PlayerToggleFlightEvent event) {
    Player player = event.getPlayer();
    if (ModulesPlugin.getInstance().getCombatManager().isInCombat(player)) {
      player.setFlying(false);
      player.setAllowFlight(false);
      event.setCancelled(true);
    }
  }
  
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onFlyBoost(PlayerMoveEvent event) {
    Player player = event.getPlayer();
    if (player.getAllowFlight() && !player.hasPermission("infused.admin") && !player.hasMetadata("printerMode")) {
      double distXZSQ = Math.pow(event.getTo().getX() - event.getFrom().getX(), 2.0D) + 
        Math.pow(event.getTo().getZ() - event.getFrom().getZ(), 2.0D);
      double distY = event.getTo().getY() - event.getFrom().getY();
      if (distXZSQ > 25.0D || distY > 2.56D) {
        event.setTo(event.getFrom());
        Logger.log(ModulesPlugin.getInstance(), "Move canceled for " + player.getName() + " - Flying too fast!");
      } 
    } 
  }
  
  @EventHandler
  public void onCombatExpireEvent(PlayerUntagEvent event) {
    FlightUtils.updateFlight(event.getPlayer());
  }
  
  @EventHandler
  public void onCombatTagEvent(PlayerTagEvent event) {
    event.getPlayer().setFlying(false);
    event.getPlayer().setAllowFlight(false);
  }
  
  @EventHandler
  public void onCombatReTagEvent(PlayerReTagEvent event) {
    event.getPlayer().setFlying(false);
    event.getPlayer().setAllowFlight(false);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */