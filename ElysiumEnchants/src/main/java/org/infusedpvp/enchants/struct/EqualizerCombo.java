package org.infusedpvp.enchants.struct;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class EqualizerCombo {
  private final UUID uuid;
  
  private final Set<UUID> attackers = new HashSet<>();
  
  public EqualizerCombo(UUID uuid) {
    this.uuid = uuid;
  }
  
  public UUID getUuid() {
    return this.uuid;
  }
  
  public Set<UUID> getAttackers() {
    return this.attackers;
  }
  
  public void addAttacker(UUID uuid) {
    this.attackers.add(uuid);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */