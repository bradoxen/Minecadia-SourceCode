package org.infusedpvp.modules.modules.types;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;

public class AntiDupeModule extends Module implements Listener {
  private final List<String> noPv = new ArrayList<>();
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerInteract(PlayerInteractEvent event) {
    if (event.hasItem() && event.getItem().getType() == Material.ANVIL && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)) {
      FPlayer fp = FPlayers.getInstance().getByPlayer(event.getPlayer());
      FLocation floc = new FLocation(event.getPlayer().getLocation());
      Faction faction = Board.getInstance().getFactionAt(floc);
      if (!fp.isInOwnTerritory() && !faction.isNone() && !event.getPlayer().isOp()) {
        event.setCancelled(true);
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);
        Bukkit.getLogger().info("[AntiDupe] Preventing ANVIL->FLOWER POT dupe by " + event.getPlayer().getName() + " at " + event.getPlayer().getLocation());
      } 
    } 
  }
  
  private boolean nearLily(Location location) {
    Block block = location.getBlock();
    for (int x = -2; x < 3; x++) {
      for (int y = -2; y < 3; y++) {
        for (int z = -2; z < 3; z++) {
          if (block.getRelative(x, y, z).getType() == Material.WATER_LILY)
            return true; 
        } 
      } 
    } 
    return false;
  }
  
  private boolean nearHopper(Location location) {
    Block block = location.getBlock();
    for (int x = -2; x < 3; x++) {
      for (int y = -2; y < 3; y++) {
        for (int z = -2; z < 3; z++) {
          if (block.getRelative(x, y, z).getType() == Material.HOPPER || block.getRelative(x, y, z).getType() == Material.HOPPER_MINECART)
            return true; 
        } 
      } 
    } 
    return false;
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  private void onClick(PlayerInteractEvent event) {
    if (event.isCancelled())
      return; 
    Block block = event.getClickedBlock();
    if (block == null)
      return; 
    if (!block.getType().equals(Material.WORKBENCH))
      return; 
    Player player = event.getPlayer();
    Location location = player.getLocation().clone();
    Block blockOn = location.getBlock();
    if (blockOn.getType().equals(Material.LADDER) || blockOn.getRelative(BlockFace.UP).getType().equals(Material.LADDER) || blockOn.getRelative(BlockFace.DOWN).getType().equals(Material.LADDER)) {
      player.sendMessage(ChatColor.RED + "To prevent a glitch, you can't open crafting tables whilst in a ladder.");
      event.setCancelled(true);
      return;
    } 
    if (blockOn.getType().equals(Material.TRAP_DOOR) || blockOn.getRelative(BlockFace.UP).getType().equals(Material.TRAP_DOOR) || blockOn.getRelative(BlockFace.DOWN).getType().equals(Material.TRAP_DOOR)) {
      player.sendMessage(ChatColor.RED + "To prevent a glitch, you can't open crafting tables whilst in a trap doors.");
      event.setCancelled(true);
    } 
  }
  
  @EventHandler
  public void onPearl(ProjectileLaunchEvent event) {
    if (event.getEntity() instanceof org.bukkit.entity.EnderPearl && event.getEntity().getShooter() instanceof Player)
      this.noPv.add(((Player)event.getEntity().getShooter()).getUniqueId().toString()); 
  }
  
  @EventHandler
  public void onLand(ProjectileHitEvent event) {
    if (event.getEntity() instanceof org.bukkit.entity.EnderPearl && event.getEntity().getShooter() instanceof Player)
      this.noPv.remove(((Player)event.getEntity().getShooter()).getUniqueId().toString()); 
  }
  
  @EventHandler
  public void onCommand(PlayerCommandPreprocessEvent event) {
    if (event.getMessage().toLowerCase().startsWith("/power")) {
      event.setCancelled(true);
      event.getPlayer().chat("/f power " + event.getMessage().replace("/power ", ""));
      return;
    } 
    if (event.getMessage().toLowerCase().startsWith("/f logout")) {
      event.setCancelled(true);
      event.getPlayer().chat("/logout");
      return;
    } 
    if (event.getMessage().toLowerCase().startsWith("/corner")) {
      event.setCancelled(true);
      event.getPlayer().chat("/f corner");
      return;
    } 
    if (event.getMessage().split(" ")[0].equalsIgnoreCase("pv") || event.getMessage().split(" ")[0].equalsIgnoreCase("chest") || event.getMessage().split(" ")[0].equalsIgnoreCase("vault"))
      if (this.noPv.contains(event.getPlayer().getUniqueId().toString())) {
        event.setCancelled(true);
        event.getPlayer().sendMessage(StringUtil.color("&cYou cannot open a PlayerVault while using an EnderPearl."));
      } else if (nearLily(event.getPlayer().getLocation())) {
        event.setCancelled(true);
        event.getPlayer().sendMessage(StringUtil.color("&cYou cannot open a PlayerVault near a LilyPad."));
      } else if (nearHopper(event.getPlayer().getLocation())) {
        event.setCancelled(true);
        event.getPlayer().sendMessage(StringUtil.color("&cYou cannot open a PlayerVault near a Hopper."));
      }  
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.noPv.remove(event.getPlayer().getUniqueId().toString());
  }
  
  @EventHandler
  public void onKick(PlayerKickEvent event) {
    this.noPv.remove(event.getPlayer().getUniqueId().toString());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDeathClipDamage(EntityDamageByEntityEvent event) {
    if (event.getDamager().isDead())
      event.setCancelled(true); 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDeathClipCommand(PlayerCommandPreprocessEvent event) {
    if (event.getPlayer().isDead())
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onDeath(PlayerDeathEvent event) {
    this.noPv.remove(event.getEntity().getUniqueId().toString());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */