// Decompiled with: FernFlower
// Class Version: 8
package org.infusedpvp.enchants.util;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.stream.Collectors;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockBreakAnimation;
import net.minecraft.server.v1_8_R3.PacketPlayOutWorldEvent;
import net.minecraft.server.v1_8_R3.RegionFile;
import net.minecraft.server.v1_8_R3.RegionFileCache;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class WorldUtil {
  private static final Function<List<String>, Predicate<? super Entity>> predicateFunction = (filters) -> new Predicate() {
    public boolean test(Object object) {
      return this.a((Entity)object);
    }

    public boolean a(Entity entity) {
      for(String filt : filters) {
        if (entity.getClass().getName().endsWith(filt)) {
          return true;
        }
      }

      return false;
    }
  };

  public static void sendWorldEffect(Block b, int effectID) {
    new PacketPlayOutWorldEvent(effectID, new BlockPosition(b.getX(), b.getY(), b.getZ()), b.getTypeId(), false);
  }

  public static void sendWorldEffect(Block b, int materialID, int effectID) {
    new PacketPlayOutWorldEvent(effectID, new BlockPosition(b.getX(), b.getY(), b.getZ()), materialID, false);
  }

  public static void sendBlockBreakAnimation(Block block, int breaks, List<Player> players) {
    PacketPlayOutBlockBreakAnimation animation = new PacketPlayOutBlockBreakAnimation(0, new BlockPosition(block.getX(), block.getY(), block.getZ()), breaks);

    for(Player pl : players) {
      ((CraftPlayer)pl).getHandle().playerConnection.sendPacket(animation);
    }

  }

  public static void sendWorldBreakPacket(Block b) {
    new PacketPlayOutWorldEvent(2001, new BlockPosition(b.getX(), b.getY(), b.getZ()), b.getTypeId(), false);
  }

  public static boolean allowEnderPortalOutsideOverworld(boolean allowed) {
    return allowed;
  }

  public static List<Entity> getNearbyEntities(Entity entity, double x, double y, double z, String... filter) {
    CraftWorld world = (CraftWorld)entity.getWorld();
    net.minecraft.server.v1_8_R3.Entity nmsEntity = ((CraftEntity)entity).getHandle();
    List<String> filters = Lists.newArrayList(filter);
    List<net.minecraft.server.v1_8_R3.Entity> raw = Lists.newArrayList();
    raw.addAll(world.getHandle().getEntities(nmsEntity, nmsEntity.getBoundingBox().grow(x, y, z)));
    return raw.stream().map(net.minecraft.server.v1_8_R3.Entity::getBukkitEntity).map((ent) -> ent).filter(predicateFunction.apply(filters)).collect(Collectors.toList());
  }

  private static void unloadRegionFolder(World world, String region) {
    File parentFolder = world.getWorldFolder();
    synchronized(RegionFileCache.class) {
      removeFiles(parentFolder);
      Iterator<Entry<File, RegionFile>> i = RegionFileCache.a.entrySet().iterator();

      while(i.hasNext()) {
        Entry<File, RegionFile> entry = i.next();

        for(File child = entry.getKey().getAbsoluteFile(); child != null; child = child.getParentFile()) {
          if (child.equals(parentFolder)) {
            i.remove();

            try {
              entry.getValue().closeFile();
            } catch (IOException var9) {
              Bukkit.getLogger().log(Level.SEVERE, null, var9);
            }
            break;
          }
        }
      }

    }
  }

  private static void removeFiles(File file) {
    if (file.isDirectory()) {
      for(File fil : file.listFiles()) {
        removeFiles(fil);
      }
    }

    removeFromCache(file);
  }

  public static void removeFromCache(File file) {
    RegionFile regionFile = RegionFileCache.a.remove(file);
    if (regionFile == null) {
      regionFile = RegionFileCache.a.remove(file.getAbsoluteFile());
      if (regionFile != null) {
        Bukkit.getLogger().info("found match in absolute instead: " + file.getAbsoluteFile());
      }
    }

    if (regionFile != null) {
      try {
        Bukkit.getLogger().info("Deleting cached regionFile: " + file.toString());
        regionFile.closeFile();
      } catch (IOException var3) {
        Bukkit.getLogger().log(Level.SEVERE, null, var3);
      }
    }

  }
}
 