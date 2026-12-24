package org.infusedpvp.inventorypets.pets.type.cursed;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class SpiderPet extends InventoryPet implements Listener {
  public static List<Location> getWebs() {
    return webs;
  }
  
  private static final List<Location> webs = new ArrayList<>();
  
  public SpiderPet() {
    super("Spider", "Spider", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2Q1NDE1NDFkYWFmZjUwODk2Y2QyNThiZGJkZDRjZjgwYzNiYTgxNjczNTcyNjA3OGJmZTM5MzkyN2U1N2YxIn19fQ==");
    setDescription("Trap nearby enemies in cobwebs and giving them Slowness 1.");
    setPetTier(PetTier.CURSED);
    setType(PetType.ACTIVE);
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 120, 180, 1, 100);
  }
  
  public String getCooldownString() {
    return "&f2 - 3 minutes";
  }
  
  public void applyActiveEffect(Player player, int level) {
    for (Entity entity : player.getNearbyEntities(8.0D, 8.0D, 8.0D)) {
      if (!(entity instanceof Player))
        continue; 
      Player other = (Player)entity;
      if (!player.canSee(other))
        continue; 
      if (FactionUtil.isAlly(player, other))
        continue; 
      trapPlayer(other, level);
    } 
    player.playEffect(EntityEffect.VILLAGER_ANGRY);
  }
  
  private void trapPlayer(Player other, int level) {
    if (other.hasMetadata("webbed"))
      return; 
    if (!LocUtil.canPvp(other, other.getLocation()))
      return; 
    if (other.getEyeLocation().getBlock().getRelative(BlockFace.UP).getType() != Material.AIR)
      return; 
    Location location = other.getLocation().add(0.0D, 0.5D, 0.0D);
    location.setX(location.getBlockX() + 0.5D);
    location.setZ(location.getBlockZ() + 0.5D);
    Block block = location.getBlock();
    if (block.getType() == Material.AIR) {
      block.setType(Material.WEB);
      webs.add(block.getLocation());
      other.setMetadata("webbed", new FixedMetadataValue(PetsPlugin.getInstance(), true));
      other.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
      RunnableBuilder.bind(() -> {
            if (other.hasMetadata("webbed"))
              other.removeMetadata("webbed", PetsPlugin.getInstance());
          }).runSyncLater(200L);
      RunnableBuilder.bind(() -> location.getBlock().setType(Material.AIR)).runSyncLater(MathUtil.scaleBetween(level, 70, 140, 1, 100));
    } 
  }
  
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onBreak(BlockBreakEvent event) {
    Block block = event.getBlock();
    if (block.getType() != Material.WEB || !webs.contains(block.getLocation()))
      return; 
    event.setCancelled(true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */