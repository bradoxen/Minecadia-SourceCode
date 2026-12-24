package org.infusedpvp.kits.struct;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class KitEnchant {
  @JsonIgnore
  private KitReward reward;
  
  private String enchant;
  
  private int min;
  
  private int max;
  
  private double chance;
  
  public KitEnchant() {}
  
  public KitEnchant(KitReward reward, String enchant, int min, int max, double chance) {
    this.reward = reward;
    this.enchant = enchant;
    this.min = min;
    this.max = max;
    this.chance = chance;
  }
  
  public String getEnchant() {
    return this.enchant;
  }
  
  public void setEnchant(String enchant) {
    this.enchant = enchant;
  }
  
  @JsonIgnore
  public KitReward getReward() {
    return this.reward;
  }
  
  @JsonIgnore
  public void setReward(KitReward reward) {
    this.reward = reward;
  }
  
  public int getMin() {
    return this.min;
  }
  
  public void setMin(int min) {
    this.min = min;
  }
  
  public int getMax() {
    return this.max;
  }
  
  public void setMax(int max) {
    this.max = max;
  }
  
  public double getChance() {
    return this.chance;
  }
  
  public void setChance(double chance) {
    this.chance = chance;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */