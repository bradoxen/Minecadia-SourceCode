package org.infusedpvp.expeditions.struct.mobs.impl.tierthree.ability;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class CorrosiveWitheringAbility extends ExpeditionMobAbility {
  public CorrosiveWitheringAbility() {
    super(ExpeditionMobAbilityType.OFFENSE, 3, 8);
  }
  
  public String getName() {
    return "Corrosive Withering";
  }
  
  public String getDescription() {
    return "Has a chance to inflict a wither effect on the player and make it so nearby mobs target you.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      return; 
    EntityDamageByEntityEvent entityDamageByEntityEvent = (EntityDamageByEntityEvent)event;
    if (!(entityDamageByEntityEvent.getEntity() instanceof Player))
      return; 
    Player player = (Player)entityDamageByEntityEvent.getEntity();
    player.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 4), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */