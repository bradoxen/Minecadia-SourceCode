package org.infusedpvp.expeditions.manager;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfive.KablooeyMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfive.ShambledSteedMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfour.UndeadJockeyMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfour.UnderdevelopedKrakenMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierone.UndeadPirateMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierone.WoundedWolfMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tiersix.CorruptedWandererMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tiersix.FrostedGolemMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierthree.CorrodedCrusaderMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tierthree.PutridHogMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.InfectedSlainMob;
import org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.LeapingArachneMob;

public class ExpeditionMobManager {
  private final ExpeditionPlugin plugin;
  
  private final List<ExpeditionMob> registeredMobs;
  
  public ExpeditionMobManager(ExpeditionPlugin plugin) {
    this.plugin = plugin;
    this.registeredMobs = new ArrayList<>();
    setup();
  }
  
  public void registerExpeditionMob(ExpeditionMob mob) {
    this.registeredMobs.add(mob);
  }
  
  public List<ExpeditionMob> filterMobsForTier(ExpeditionTier tier) {
    return this.registeredMobs.stream().filter(expeditionMob -> (expeditionMob.getTier() == tier)).collect(Collectors.toList());
  }
  
  public ExpeditionMob getByName(String name) {
    return this.registeredMobs.stream().filter(expeditionMob -> expeditionMob.getName().equals(name)).findFirst().orElse(null);
  }
  
  private void setup() {
    registerExpeditionMob(new UndeadPirateMob());
    registerExpeditionMob(new WoundedWolfMob());
    registerExpeditionMob(new CorrodedCrusaderMob());
    registerExpeditionMob(new PutridHogMob());
    registerExpeditionMob(new LeapingArachneMob());
    registerExpeditionMob(new InfectedSlainMob());
    registerExpeditionMob(new UndeadJockeyMob());
    registerExpeditionMob(new UnderdevelopedKrakenMob());
    registerExpeditionMob(new KablooeyMob());
    registerExpeditionMob(new ShambledSteedMob());
    registerExpeditionMob(new CorruptedWandererMob());
    registerExpeditionMob(new FrostedGolemMob());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */