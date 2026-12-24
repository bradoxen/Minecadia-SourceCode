package org.infusedpvp.envoys.envoylogic;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.envoys.EnvoyPlugin;
import org.infusedpvp.envoys.autostart.AutoStart;
import org.infusedpvp.envoys.config.api.Envoy;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;

public class EnvoySpawnLogic implements Listener {
   public static final Set<String> runningEnvoyTypes = Collections.newSetFromMap(new ConcurrentHashMap());

   public static boolean start(String envoyType) {
      if (runningEnvoyTypes.contains(envoyType)) {
         return false;
      } else {
         Envoy envoy = (Envoy)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy1) -> {
            return envoy1.type_name.equals(envoyType);
         }).findFirst().orElse((Object)null);
         if (envoy == null) {
            return false;
         } else {
            AutoStart.onStart(envoy);

            try {
               ItemStack blockStack = EnvoyPlugin.getInstance().getEssentials().getItemDb().get(envoy.block_material);
               if (blockStack == null) {
                  throw new Exception("invalid block_material for " + envoy.type_name);
               } else if (envoy.chest_locations.isEmpty()) {
                  return false;
               } else {
                  envoy.chest_locations = newShuffledSet(envoy.chest_locations);
                  envoy.chest_locations.stream().limit((long)envoy.chest_spawn_limit).map(LocUtil::deserializeLocation).forEach((location) -> {
                     if (!location.getChunk().isLoaded()) {
                        location.getChunk().load();
                     }

                     Hologram hologram = HologramsAPI.createHologram(EnvoyPlugin.getInstance(), location.clone().add(0.5D, 1.5D, 0.5D));
                     hologram.appendTextLine(StringUtil.color(EnvoyPlugin.getInstance().getConfigService().getConfig().envoy_holo_format.replace("{display_name}", envoy.display_name)));
                     location.getWorld().getBlockAt(location).setType(blockStack.getType());
                     location.getWorld().getBlockAt(location).setMetadata("envoyHolo", new FixedMetadataValue(EnvoyPlugin.getInstance(), hologram));
                     location.getWorld().getBlockAt(location).setMetadata("envoyType", new FixedMetadataValue(EnvoyPlugin.getInstance(), envoy.type_name));
                  });
                  ((NotificationFeature)FeatureManager.getInstance().getByClass(NotificationFeature.class)).performIfEnabled(NotificationType.ENVOYS, (player) -> {
                     player.sendMessage(EnvoyPlugin.prefix(envoy.spawn_message_format.replace("{display_name}", envoy.display_name)));
                  });
                  runningEnvoyTypes.add(envoyType);
                  startEndTimer(envoy);
                  return true;
               }
            } catch (Exception var3) {
               EnvoyPlugin.panic(var3);
               return false;
            }
         }
      }
   }

   public static boolean stop(String envoyType) {
      try {
         List<Location> locations = (List)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy) -> {
            return envoy.type_name.equals(envoyType);
         }).flatMap((envoy) -> {
            return envoy.chest_locations.stream().map(LocUtil::deserializeLocation);
         }).collect(Collectors.toList());
         if (locations.isEmpty()) {
            return false;
         }

         HashSet<World> worlds = new HashSet();
         Iterator var3 = locations.iterator();

         Location location;
         while(var3.hasNext()) {
            location = (Location)var3.next();
            worlds.add(location.getWorld());
         }

         var3 = worlds.iterator();

         while(var3.hasNext()) {
            World world = (World)var3.next();
            Iterator var5 = world.getEntitiesByClass(FallingBlock.class).iterator();

            while(var5.hasNext()) {
               FallingBlock fallingBlock = (FallingBlock)var5.next();
               if (fallingBlock.hasMetadata("envoyType")) {
                  fallingBlock.remove();
               }
            }
         }

         var3 = locations.iterator();

         while(var3.hasNext()) {
            location = (Location)var3.next();
            location.getBlock().setType(Material.AIR);
            if (location.getBlock().hasMetadata("envoyHolo")) {
               Hologram asyncHolo = (Hologram)((MetadataValue)location.getBlock().getMetadata("envoyHolo").get(0)).value();
               asyncHolo.delete();
            }
         }
      } catch (Throwable var7) {
         EnvoyPlugin.panic(var7);
         return false;
      }

      EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy2) -> {
         return envoy2.type_name.equals(envoyType);
      }).findFirst().ifPresent((envoy) -> {
         Bukkit.broadcastMessage(StringUtil.color(EnvoyPlugin.prefix(envoy.ended_message_format).replace("{display_name}", envoy.display_name)));
      });
      runningEnvoyTypes.remove(envoyType);
      return true;
   }

   private static void startEndTimer(final Envoy envoy) {
      (new BukkitRunnable() {
         final AtomicLong secondsLeft;

         {
            this.secondsLeft = new AtomicLong((long)envoy.minutes_active * 60L);
         }

         public void run() {
            if (!EnvoySpawnLogic.runningEnvoyTypes.contains(envoy.type_name)) {
               this.cancel();
            } else {
               Material blockMaterial;
               try {
                  ItemStack blockStack = EnvoyPlugin.getInstance().getEssentials().getItemDb().get(envoy.block_material);
                  if (blockStack == null) {
                     throw new Exception("invalid block_material for " + envoy.type_name);
                  }

                  blockMaterial = blockStack.getType();
               } catch (Exception var9) {
                  var9.printStackTrace();
                  EnvoySpawnLogic.runningEnvoyTypes.remove(envoy.type_name);
                  this.cancel();
                  return;
               }

               boolean foundExistingChest = false;
               Iterator var3 = ((List)envoy.chest_locations.stream().map(LocUtil::deserializeLocation).collect(Collectors.toList())).iterator();

               while(var3.hasNext()) {
                  Location location = (Location)var3.next();
                  if (location.getBlock().getType() == blockMaterial) {
                     foundExistingChest = true;
                     break;
                  }
               }

               boolean foundFallingEnvoyBlock = false;
               Set<World> worlds = EnvoySpawnLogic.getWorlds(envoy.type_name);
               Iterator var5 = worlds.iterator();

               while(true) {
                  while(var5.hasNext()) {
                     World world = (World)var5.next();
                     Iterator var7 = world.getEntitiesByClass(FallingBlock.class).iterator();

                     while(var7.hasNext()) {
                        FallingBlock fallingBlock = (FallingBlock)var7.next();
                        if (fallingBlock.hasMetadata("envoyType")) {
                           foundFallingEnvoyBlock = true;
                           break;
                        }
                     }
                  }

                  if (!foundExistingChest && !foundFallingEnvoyBlock) {
                     EnvoySpawnLogic.runningEnvoyTypes.remove(envoy.type_name);
                     this.cancel();
                     return;
                  }

                  long secLeft = this.secondsLeft.get();
                  this.secondsLeft.decrementAndGet();
                  if (secLeft <= 0L) {
                     EnvoySpawnLogic.stop(envoy.type_name);
                     this.cancel();
                  } else if (secLeft <= 60L && secLeft % 15L == 0L || secLeft <= 10L) {
                     String msg = EnvoyPlugin.prefix(EnvoyPlugin.getInstance().getConfigService().getConfig().timer_end_message_format.replace("{display_name}", envoy.display_name).replace("{time}", TimeUnits.convertMillisToString(secLeft * 1000L, true)));
                     ((NotificationFeature)FeatureManager.getInstance().getByClass(NotificationFeature.class)).performIfEnabled(NotificationType.ENVOYS, (player) -> {
                        player.sendMessage(msg);
                     });
                  }

                  return;
               }
            }
         }
      }).runTaskTimer(EnvoyPlugin.getInstance(), 20L, 20L);
   }

   public static <T> Set<T> newShuffledSet(Collection<T> collection) {
      ArrayList<T> shuffleMe = new ArrayList(collection);
      Collections.shuffle(shuffleMe);
      return new LinkedHashSet(shuffleMe);
   }

   private static Set<World> getWorlds(String envoyType) {
      List<Location> locations = (List)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy) -> {
         return envoy.type_name.equals(envoyType);
      }).flatMap((envoy) -> {
         return envoy.chest_locations.stream().map(LocUtil::deserializeLocation);
      }).collect(Collectors.toList());
      HashSet<World> worlds = new HashSet();
      Iterator var3 = locations.iterator();

      while(var3.hasNext()) {
         Location location = (Location)var3.next();
         worlds.add(location.getWorld());
      }

      return worlds;
   }

   @EventHandler(
      priority = EventPriority.LOW
   )
   public void onEntityChangeBlock(EntityChangeBlockEvent event) {
      FallingBlock fallingBlock;
      if (event.getEntity() != null && event.getEntity().getType() == EntityType.FALLING_BLOCK && (fallingBlock = (FallingBlock)event.getEntity()).hasMetadata("envoyType")) {
         event.setCancelled(true);

         try {
            String envoyTypeStr = ((MetadataValue)fallingBlock.getMetadata("envoyType").get(0)).asString();
            Envoy envoy = (Envoy)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy1) -> {
               return envoy1.type_name.equals(envoyTypeStr);
            }).findFirst().orElseThrow(() -> {
               return new Exception("invalid envoyType in falling block");
            });
            if (!envoy.chest_locations.contains(LocUtil.serializeLocation(event.getBlock().getLocation()))) {
               return;
            }

            ItemStack typeStack = EnvoyPlugin.getInstance().getEssentials().getItemDb().get(envoy.block_material, 1);
            event.getBlock().setType(typeStack.getType());
            event.getBlock().setMetadata("envoyType", new FixedMetadataValue(EnvoyPlugin.getInstance(), envoyTypeStr));
            Hologram hologram = HologramsAPI.createHologram(EnvoyPlugin.getInstance(), event.getBlock().getLocation().clone().add(0.5D, 1.5D, 0.5D));
            hologram.appendTextLine(StringUtil.color(EnvoyPlugin.getInstance().getConfigService().getConfig().envoy_holo_format.replace("{display_name}", envoy.display_name)));
         } catch (Exception var7) {
            EnvoyPlugin.panic(var7);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onBlockBreak(BlockBreakEvent event) {
   }
}
