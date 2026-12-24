package org.infusedpvp.expeditions.tasks;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.expeditions.manager.ExpeditionManager;
import org.infusedpvp.expeditions.struct.chest.ChestLocation;
import org.infusedpvp.expeditions.struct.chest.ChestStatus;

public class ChestWaveTask extends BukkitRunnable {
  private final ExpeditionManager expeditionManager;
  
  public ChestWaveTask(ExpeditionManager expeditionManager) {
    this.expeditionManager = expeditionManager;
  }
  
  public void run() {
    for (ChestLocation location : this.expeditionManager.getLocations()) {
      if (location.getStatus() == ChestStatus.CLAIMING || location.getStatus() == ChestStatus.ATTACKING) {
        if (location.getTimeToRemove() == 0) {
          location.getActiveMobs().forEach(Entity::remove);
          location.getActiveMobs().clear();
          location.setStatus(ChestStatus.WAITING);
          location.setLastTick(30);
          location.updateHologram(true);
          continue;
        } 
        location.setTimeToRemove(location.getTimeToRemove() - 1);
        location.getActiveMobs().removeIf(entity -> (entity == null || entity.isDead()));
        if (!location.getActiveMobs().isEmpty() || location.getStatus() == ChestStatus.CLAIMING)
          continue; 
        location.setStatus(ChestStatus.WAITING);
        location.setLastTick(30);
        location.updateHologram(true);
        continue;
      } 
      location.updateTick();
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */