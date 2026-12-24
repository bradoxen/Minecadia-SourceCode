package org.infusedpvp.expeditions.struct.bonus;

public enum BonusType {
  EXTRA_REWARDS("&a&lReward Multiplier", "Get up to {0}x more rewards."),
  EXTRA_XP("&b&lXP Multiplier", "Get up to {0}x more XP");
  
  private final String displayName;
  
  private final String lore;
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public String getLore() {
    return this.lore;
  }
  
  BonusType(String displayName, String lore) {
    this.displayName = displayName;
    this.lore = lore;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */