package org.infusedpvp.kits.struct;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.DeserializedItemStack;
import org.infusedpvp.commons.utils.SerializedItemStack;
import org.infusedpvp.enchants.struct.Rarity;

public class KitReward {
  private String item;
  
  private double chance;
  
  private Rarity rarity;
  
  private int cost;
  
  private int min;
  
  private int max;
  
  private String command;
  
  private Set<KitEnchant> enchants;
  
  public KitReward(ItemStack item) {
    this.item = new SerializedItemStack(item).get();
    this.chance = 1.0D;
    this.cost = 1000;
    this.rarity = Rarity.COMMON;
    this.command = "";
    this.min = 1;
    this.max = 1;
    this.enchants = new HashSet<>();
  }
  
  public KitReward() {}
  
  public KitReward(String item) {
    this.item = item;
  }
  
  public String getCommand() {
    return this.command;
  }
  
  public void setCommand(String command) {
    this.command = command;
  }
  
  public Set<KitEnchant> getEnchants() {
    return this.enchants;
  }
  
  public void setEnchants(Set<KitEnchant> enchants) {
    this.enchants = enchants;
  }
  
  public int getMax() {
    return this.max;
  }
  
  public void setMax(int max) {
    this.max = max;
  }
  
  public int getMin() {
    return this.min;
  }
  
  public void setMin(int min) {
    this.min = min;
  }
  
  public int getCost() {
    return this.cost;
  }
  
  public void setCost(int cost) {
    this.cost = cost;
  }
  
  public String getItem() {
    return this.item;
  }
  
  public Rarity getRarity() {
    return this.rarity;
  }
  
  public void setRarity(Rarity rarity) {
    this.rarity = rarity;
  }
  
  public double getChance() {
    return this.chance;
  }
  
  public void setChance(double chance) {
    this.chance = chance;
  }
  
  @JsonIgnore
  public ItemStack getItemStack() {
    DeserializedItemStack itemStack = new DeserializedItemStack(this.item);
    return itemStack.get();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */