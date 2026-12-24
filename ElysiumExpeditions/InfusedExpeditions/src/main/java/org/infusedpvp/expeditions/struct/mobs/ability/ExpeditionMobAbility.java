package org.infusedpvp.expeditions.struct.mobs.ability;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.event.Event;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;

public abstract class ExpeditionMobAbility {
  private final ExpeditionMobAbilityType type;
  
  private final int min;
  
  private final int max;
  
  public ExpeditionMobAbilityType getType() {
    return this.type;
  }
  
  public int getMin() {
    return this.min;
  }
  
  public int getMax() {
    return this.max;
  }
  
  public ExpeditionMobAbility(ExpeditionMobAbilityType type, int min, int max) {
    this.type = type;
    this.min = min;
    this.max = max;
  }
  
  public boolean activate() {
    if (this.min == -1 && this.max == -1)
      return false; 
    int chance = ThreadLocalRandom.current().nextInt(100) + 1;
    return (chance >= this.min && chance <= this.max);
  }
  
  public abstract String getName();
  
  public abstract String getDescription();
  
  public abstract void execute(ExpeditionMob paramExpeditionMob, Event paramEvent);
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */