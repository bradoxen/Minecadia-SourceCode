package org.infusedpvp.expeditions.struct.mobs.impl.tiersix.ability;

import org.bukkit.event.Event;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class TeleporterAbility extends ExpeditionMobAbility {
  public TeleporterAbility() {
    super(ExpeditionMobAbilityType.DEFENSE, -1, -1);
  }
  
  public String getName() {
    return "Teleporter";
  }
  
  public String getDescription() {
    return "This enderman will be able to teleport to or away from a player, leaving the lasting effect of when will it die.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {}
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */