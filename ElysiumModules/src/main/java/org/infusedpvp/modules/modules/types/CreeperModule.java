package org.infusedpvp.modules.modules.types;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "CREEPER_FIXES")
public class CreeperModule extends Module implements Listener {
  @EventHandler
  public void onCreeperPlace(PlayerInteractEvent event) {
    ItemStack item = event.getItem();
    if (!event.hasBlock() || !event.hasItem())
      return; 
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    if (item.getType() != Material.MONSTER_EGG)
      return; 
    if (item.getDurability() != 50)
      return; 
    if (event.getBlockFace() != BlockFace.UP)
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onEntitySpawn(CreatureSpawnEvent event) {
    if (event.getEntityType() != EntityType.CREEPER)
      return; 
    Block block = event.getEntity().getLocation().getBlock();
    if (block.isLiquid() || block.getType().name().contains("DOOR"))
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onCreeper(PlayerInteractEvent event) {
    Player player = event.getPlayer();
    Block block = event.getClickedBlock();
    ItemStack item = event.getItem();
    if (!event.hasBlock() || !event.hasItem())
      return; 
    if (block.getType() != Material.MOB_SPAWNER)
      return; 
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    if (item.getType() != Material.MONSTER_EGG)
      return; 
    if (item.getDurability() != 50)
      return; 
    BlockFace blockFace = event.getBlockFace();
    Location clickedLocation = event.getClickedBlock().getLocation().clone();
    clickedLocation.add(blockFace.getModX() + 0.5D, blockFace.getModY(), blockFace.getModZ() + 0.5D);
    Creeper creeper = (Creeper)player.getWorld().spawnEntity(clickedLocation, EntityType.CREEPER);
    if (player.getItemInHand().getAmount() == 1) {
      player.setItemInHand(null);
    } else {
      player.getItemInHand().setAmount(item.getAmount() - 1);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */