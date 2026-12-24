package org.infusedpvp.expeditions.tasks;

import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.expeditions.manager.ExpeditionManager;
import org.infusedpvp.expeditions.struct.chest.ChestLocation;

public class MobDistanceTask extends BukkitRunnable {
  private final ExpeditionManager expeditionManager;
  
  public MobDistanceTask(ExpeditionManager expeditionManager) {
    this.expeditionManager = expeditionManager;
  }
  
  public void run() {
    for (ChestLocation location : this.expeditionManager.getLocations()) {
      if (location.getActiveMobs().isEmpty())
        continue; 
      for (Entity entity : location.getActiveMobs()) {
        if (entity.isDead() || entity.getLocation().distance(location.getLocation()) <= 12.0D)
          continue; 
        entity.teleport(location.getLocation());
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */