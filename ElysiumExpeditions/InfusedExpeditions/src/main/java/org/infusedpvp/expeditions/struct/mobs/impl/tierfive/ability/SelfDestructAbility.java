package org.infusedpvp.expeditions.struct.mobs.impl.tierfive.ability;

import org.bukkit.event.Event;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class SelfDestructAbility extends ExpeditionMobAbility {
  public SelfDestructAbility() {
    super(ExpeditionMobAbilityType.DEFENSE, -1, -1);
  }
  
  public String getName() {
    return "Self Destruct";
  }
  
  public String getDescription() {
    return "When this creeper is on low health, there will be a chance for it to self destruct causing massive damage.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {}
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */