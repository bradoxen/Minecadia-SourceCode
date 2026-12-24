package org.infusedpvp.expeditions.struct.mobs.impl.tierfour.abilities;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class KrakenTeleport extends ExpeditionMobAbility {
  public KrakenTeleport() {
    super(ExpeditionMobAbilityType.DEFENSE, 1, 50);
  }
  
  public String getName() {
    return "Squid Grasp";
  }
  
  public String getDescription() {
    return "This squid sticks on your head while dealing damage can potentially blind you.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      return; 
    EntityDamageByEntityEvent newEvent = (EntityDamageByEntityEvent)event;
    if (newEvent.isCancelled())
      return; 
    final Entity e = newEvent.getEntity();
    if (!(newEvent.getDamager() instanceof Player))
      return; 
    final Player player = (Player)newEvent.getDamager();
    new BukkitRunnable() {
        int gay = 0;
        
        public void run() {
          if (this.gay++ < 5) {
            e.teleport(player.getEyeLocation());
            EntityUtil.damagePlayer(player, 2.0D);
          } else {
            cancel();
          } 
        }
      }.runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 2L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */