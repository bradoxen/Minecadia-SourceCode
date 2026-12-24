package org.infusedpvp.kits.vkit.tasks;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.armorsets.util.ParticleEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;

public class PyromancerAbilityTask extends BukkitRunnable {
  private final Player entity;
  
  private final int radius;
  
  private int counter;
  
  public PyromancerAbilityTask(Player entity, int radius) {
    this.entity = entity;
    this.radius = radius;
    this.counter = 0;
  }
  
  public static List<Vector> getHollowCube(Location corner1, Location corner2) {
    List<Vector> result = new ArrayList<>();

    int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
    int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
    int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
    int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
    int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
    int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());

    for (int i = minX; i <= maxX; i++) {
      for (int j = minZ; j <= maxZ; j++) {
        result.add(new Vector(i, minY, j));
        result.add(new Vector(i, maxY, j));
      } 
    }

    for (int x = minX; x <= maxX; x++) {
      for (int y = minY; y <= maxY; y++) {
        result.add(new Vector(x, y, minZ));
        result.add(new Vector(x, y, maxZ));
      } 
    }

    for (int z = minZ; z <= maxZ; z++) {
      for (int y = minY; y <= maxY; y++) {
        result.add(new Vector(minX, y, z));
        result.add(new Vector(maxX, y, z));
      } 
    }

    return result;
  }
  
  public void run() {
    if (this.entity.isDead() || this.counter >= 14) {
      cancel();
      return;
    }

    Location location = this.entity.getLocation();
    Location cornerOne = new Location(location.getWorld(), location.getX() - this.radius, location.getY() - this.radius, location.getZ() - this.radius);
    Location cornerTwo = new Location(location.getWorld(), location.getX() + this.radius, location.getY() + this.radius, location.getZ() + this.radius);

    List<Vector> vectors = getHollowCube(cornerOne, cornerTwo);
    for (Vector vector : vectors)
      ParticleEffect.FLAME.display(0.0F, 0.0F, 0.0F, 0.01F, 1, vector.toLocation(this.entity.getWorld()), 50.0D);

    RunnableBuilder.bind(() -> {
          double searchRadius = this.radius / 2.0D + 1.0D;
          this.entity.getNearbyEntities(searchRadius, searchRadius, searchRadius).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, this.entity)).forEach(player -> player.damage(Math.max(player.getHealth(), 20.0D) * 0.15D, this.entity));
        }).runSync();

    this.counter++;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */