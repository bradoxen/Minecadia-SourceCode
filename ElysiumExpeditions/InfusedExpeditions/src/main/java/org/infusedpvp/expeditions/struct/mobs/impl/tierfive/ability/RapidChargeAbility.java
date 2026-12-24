package org.infusedpvp.expeditions.struct.mobs.impl.tierfive.ability;

import org.bukkit.event.Event;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class RapidChargeAbility extends ExpeditionMobAbility {
  public RapidChargeAbility() {
    super(ExpeditionMobAbilityType.OFFENSE, -1, -1);
  }
  
  public String getName() {
    return "Rapid Charge";
  }
  
  public String getDescription() {
    return "This steed will start a charging period and suddenly burst towards a player dealing massive damage.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {}
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */