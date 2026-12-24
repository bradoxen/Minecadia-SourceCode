package org.infusedpvp.envoys.placemode;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.metadata.MetadataValue;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.envoys.EnvoyPlugin;

public class PlaceMode implements Listener {
   public static void showPlaceLocations(Player player, String envoyType) {
      EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy) -> {
         return envoy.type_name.equals(envoyType);
      }).flatMap((envoy) -> {
         return envoy.chest_locations.stream().map(LocUtil::deserializeLocation);
      }).filter((location) -> {
         return location.getWorld().equals(player.getWorld()) && location.distanceSquared(player.getLocation()) < 1600.0D;
      }).forEach((location) -> {
         player.sendBlockChange(location, Material.EMERALD_BLOCK, (byte)0);
      });
   }

   public static void hidePlaceLocations(Player player, String envoyType) {
      EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy) -> {
         return envoy.type_name.equals(envoyType);
      }).flatMap((envoy) -> {
         return envoy.chest_locations.stream().map(LocUtil::deserializeLocation);
      }).filter((location) -> {
         return location.getWorld().equals(player.getWorld());
      }).forEach((location) -> {
         player.sendBlockChange(location, location.getBlock().getType(), location.getBlock().getData());
      });
   }

   @EventHandler
   public void onPlace(BlockPlaceEvent event) {
      if (event.getPlayer().hasMetadata("envoy-place-mode")) {
         event.setCancelled(true);
      }

   }

   @EventHandler
   public void onBreak(BlockBreakEvent event) {
      if (event.getPlayer().hasMetadata("envoy-place-mode")) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onInteract(PlayerInteractEvent event) {
      Player player = event.getPlayer();
      if (player.hasMetadata("envoy-place-mode")) {
         event.setCancelled(true);
         String envoyType = ((MetadataValue)player.getMetadata("envoy-place-mode").get(0)).asString();
         if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getItem() != null && event.getItem().getType() == Material.EMERALD_BLOCK) {
            Location blockLoc = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation();
            EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy) -> {
               return envoy.type_name.equals(envoyType);
            }).forEach((envoy) -> {
               envoy.chest_locations.add(LocUtil.serializeLocation(blockLoc));
               RunnableBuilder.bind(() -> {
                  player.sendBlockChange(blockLoc, Material.EMERALD_BLOCK, (byte)0);
               }).runSyncLater(1L);
               player.sendMessage(EnvoyPlugin.prefix("&aAdded location to " + envoyType));
            });
            EnvoyPlugin.getInstance().getConfigService().saveConfig();
         } else if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy) -> {
               return envoy.type_name.equals(envoyType);
            }).forEach((envoy) -> {
               envoy.chest_locations.remove(LocUtil.serializeLocation(event.getClickedBlock().getLocation()));
               player.sendMessage(EnvoyPlugin.prefix("&aRemoved location from " + envoyType));
            });
            EnvoyPlugin.getInstance().getConfigService().saveConfig();
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      Location from = event.getFrom();
      Location to = event.getTo();
      if (player.hasMetadata("envoy-place-mode") && (from.getBlockX() != to.getBlockX() || from.getBlockZ() != to.getBlockZ() || from.getBlockY() != to.getBlockY())) {
         String envoyType = ((MetadataValue)player.getMetadata("envoy-place-mode").get(0)).asString();
         showPlaceLocations(player, envoyType);
      }

   }
}
