package org.infusedpvp.expeditions.struct.mobs.impl.tierfour.abilities;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class MonstrousLeapAbility extends ExpeditionMobAbility {
  public MonstrousLeapAbility() {
    super(ExpeditionMobAbilityType.OFFENSE, 1, 5);
  }
  
  public String getName() {
    return "Monstrous Leap";
  }
  
  public String getDescription() {
    return "This spider leaps at you with all its will and causes immense pain.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      return; 
    EntityDamageByEntityEvent entityDamageByEntityEvent = (EntityDamageByEntityEvent)event;
    if (!(entityDamageByEntityEvent.getEntity() instanceof Player))
      return; 
    Player player = (Player)entityDamageByEntityEvent.getEntity();
    Location toGo = player.getLocation();
    Vector direction = toGo.subtract(entityDamageByEntityEvent.getEntity().getLocation()).toVector().normalize();
    entityDamageByEntityEvent.getEntity().setVelocity(direction);
    RunnableBuilder.bind(() -> entityDamageByEntityEvent.getEntity().setVelocity(new Vector(0, 0, 0))).runSyncLater(20L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */