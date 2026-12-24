package org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.ability;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class InfectedSlainInfectAbility extends ExpeditionMobAbility {
  public InfectedSlainInfectAbility() {
    super(ExpeditionMobAbilityType.OFFENSE, 3, 8);
  }
  
  public String getName() {
    return "Infect";
  }
  
  public String getDescription() {
    return "Each hit has a chance to infect poison on the player.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      return; 
    EntityDamageByEntityEvent entityDamageByEntityEvent = (EntityDamageByEntityEvent)event;
    if (!(entityDamageByEntityEvent.getEntity() instanceof Player))
      return; 
    Player player = (Player)entityDamageByEntityEvent.getEntity();
    player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 80, 4), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */