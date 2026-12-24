package org.infusedpvp.expeditions.struct.mobs.impl.tierone.ability;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;
import org.infusedpvp.expeditions.utils.task.BleedTask;

public class WoundedWolfBiteAbility extends ExpeditionMobAbility {
  public WoundedWolfBiteAbility() {
    super(ExpeditionMobAbilityType.OFFENSE, 3, 9);
  }
  
  public String getName() {
    return "Wolf Bite";
  }
  
  public String getDescription() {
    return "Has a chance to cause a bleed effect when attacked.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      return; 
    EntityDamageByEntityEvent entityDamageByEntityEvent = (EntityDamageByEntityEvent)event;
    if (!(entityDamageByEntityEvent.getEntity() instanceof Player))
      return; 
    Player player = (Player)entityDamageByEntityEvent.getEntity();
    new BleedTask(player, RandomUtil.getRandInt(3, 6)).runTaskTimer(ExpeditionPlugin.getInstance(), 5L, 8L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */