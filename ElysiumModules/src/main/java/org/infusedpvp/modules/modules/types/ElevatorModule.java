package org.infusedpvp.modules.modules.types;

import org.apache.commons.lang.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.material.Openable;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "ELEVATOR")
public class ElevatorModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.LOW)
  public void onSignClick(PlayerInteractEvent event) {
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    Block block = event.getClickedBlock();
    if (block == null || !block.getType().name().contains("SIGN"))
      return; 
    Sign sign = (Sign)block.getState();
    if (ChatColor.stripColor(sign.getLine(0)).equals("[Elevator]")) {
      event.setCancelled(true);
      boolean up = (sign.getLine(1).contains("Up") || sign.getLine(1).contains("Top"));
      Player player = event.getPlayer();
      Location location = findValidLocation(sign.getLocation(), up);
      if (location != null) {
        RunnableBuilder.bind(() -> {
              location.setYaw(player.getLocation().getYaw());
              location.setPitch(player.getLocation().getPitch());
              player.teleport(location.add(0.0D, 1.0D, 0.0D), PlayerTeleportEvent.TeleportCause.PLUGIN);
            }).runSync();
      } else {
        player.sendMessage(StringUtil.color("&6&l[!] &cUnable to find a valid location to teleport to."));
      } 
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onSignChange(SignChangeEvent event) {
    if (!event.getLine(0).equalsIgnoreCase("[Elevator]"))
      return; 
    Player player = event.getPlayer();
    String status = event.getLine(1);
    if (status != null && !status.equalsIgnoreCase("Top") && !status.equalsIgnoreCase("Up") && (!player.isOp() || (!status.equalsIgnoreCase("Bottom") && !status.equalsIgnoreCase("Down")))) {
      event.getBlock().breakNaturally();
      if (player.isOp()) {
        player.sendMessage(StringUtil.colorFormat("&6&l[!] &cThe only possible elevator directions are: Up, Top, Bottom, Down"));
      } else {
        player.sendMessage(StringUtil.colorFormat("&6&l[!] &cThe only possible elevator directions are: Up, Top"));
      } 
      return;
    } 
    event.setLine(0, StringUtil.color("&9[Elevator]"));
    event.setLine(1, WordUtils.capitalizeFully(status));
    event.setLine(2, "");
    event.setLine(3, "");
  }
  
  private Location findValidLocation(Location location, boolean up) {
    Location toReturn = null;
    Block lastFloor = null;
    int sinceLastFloor = 0;
    if (up) {
      for (int y = location.getBlockY(); y <= 256; y++) {
        Block blockAt = location.getWorld().getBlockAt(location.getBlockX(), y, location.getBlockZ());
        boolean b = willWork(blockAt);
        if (!b) {
          sinceLastFloor = 0;
          lastFloor = blockAt;
        } else if (lastFloor != null && ++sinceLastFloor >= 2) {
          toReturn = blockAt.getLocation().add(0.5D, -1.0D, 0.5D);
          break;
        } 
      } 
    } else {
      for (int y = location.getBlockY(); y >= 0; y--) {
        Block blockAt = location.getWorld().getBlockAt(location.getBlockX(), y, location.getBlockZ());
        boolean b = willWork(blockAt);
        if (!b) {
          sinceLastFloor = 0;
          lastFloor = blockAt;
        } else if (lastFloor != null && ++sinceLastFloor >= 2 && !willWork(blockAt.getRelative(BlockFace.DOWN))) {
          toReturn = blockAt.getLocation().add(0.5D, 0.0D, 0.5D);
          break;
        } 
      } 
    } 
    return toReturn;
  }
  
  private boolean willWork(Block block) {
    Material material = block.getType();
    if (material == Material.AIR)
      return true; 
    if (block.isLiquid())
      return true; 
    if (!material.isBlock())
      return true; 
    if (material.toString().equals("GRASS_BLOCK") || material.toString().equals("GRASS_PATH"))
      return false; 
    if (material.toString().contains("GRASS"))
      return true; 
    String name = material.name();
    if (block.getState() instanceof Openable) {
      Openable openable = (Openable)block.getState();
      return openable.isOpen();
    } 
    return (name.contains("BANNER") || name.contains("SIGN") || name.contains("FLOWER") || name.contains("DOOR"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */