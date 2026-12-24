package org.infusedpvp.expeditions.tasks;

import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.bonus.ExpeditionBonus;

public class BoosterExpirationTask extends BukkitRunnable {
  public void run() {
    if (ExpeditionPlugin.getInstance().getExpeditionManager().getCurrentBonuses().isEmpty())
      return; 
    for (ExpeditionBonus bonus : ExpeditionPlugin.getInstance().getExpeditionManager().getCurrentBonuses()) {
      if (bonus.isValid())
        continue; 
      bonus.expire();
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */