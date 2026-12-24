package org.infusedpvp.expeditions.struct.chest;

public enum ChestStatus {
  WAITING("&a&lWAVE CLEARED", "&eTime Left: &f{0}"),
  CLAIMING("&a&lWAVE DEFEATED", "&fClick here to claim the rewards!"),
  ATTACKING("&e&lATTACKING", "&fKill the creatures to get the rewards!");
  
  private final String displayName;
  
  private final String lore;
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public String getLore() {
    return this.lore;
  }
  
  ChestStatus(String displayName, String lore) {
    this.displayName = displayName;
    this.lore = lore;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */