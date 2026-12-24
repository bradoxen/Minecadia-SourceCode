package org.infusedpvp.enchants.listener;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.LocUtil;

public class DamageIndicatorListener implements Listener {
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
      return; 
    final Player victim = (Player)event.getEntity();
    Player damager = (Player)event.getDamager();
    final Location victimLoc = victim.getLocation();
    if (!LocUtil.canPvp(victim, victimLoc) || !LocUtil.canPvp(damager, damager.getLocation()))
      return; 
    final double oldHealth = victim.getHealth();
    RunnableBuilder.bind(new BukkitRunnable() {
          public void run() {
            double diff = Math.round(victim.getHealth() - oldHealth);
            if (diff >= 2.0D)
              return; 
            double rounded = Math.abs(diff);
            if (rounded <= 1.5D)
              return; 
            IndicatorUtil.sendToNearbyPlayers(victim, victimLoc, 10.0D, StringUtil.color(((rounded <= 4.0D) ? "&e&l" : ((rounded <= 10.0D) ? "&c&l" : "&4&l")) + "- " + Math.abs(diff) + " HP"));
          }
        }).runSyncLater(1L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */