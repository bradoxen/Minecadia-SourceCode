package org.infusedpvp.expeditions.struct.mobs.impl.tierone.ability;

import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class UndeadPirateFastShooterAbility extends ExpeditionMobAbility {
  public UndeadPirateFastShooterAbility() {
    super(ExpeditionMobAbilityType.OFFENSE, 1, 4);
  }
  
  public String getName() {
    return "Rapid Fire";
  }
  
  public String getDescription() {
    return "Has a chance to fire a burst of arrows to deplete the enemy's armor durability.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      return; 
    EntityDamageByEntityEvent entityDamageByEntityEvent = (EntityDamageByEntityEvent)event;
    if (!(entityDamageByEntityEvent.getEntity() instanceof Player))
      return; 
    final Player entity = (Player)entityDamageByEntityEvent.getEntity();
    final LivingEntity damager = (LivingEntity)entityDamageByEntityEvent.getDamager();
    new BukkitRunnable() {
        int iter = 0;
        
        public void run() {
          if (this.iter < 4) {
            Vector direction = entity.getLocation().toVector().subtract(damager.getLocation().toVector()).normalize();
            damager.launchProjectile(Arrow.class, direction);
            this.iter++;
          } else {
            cancel();
          } 
        }
      }.runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 8L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */