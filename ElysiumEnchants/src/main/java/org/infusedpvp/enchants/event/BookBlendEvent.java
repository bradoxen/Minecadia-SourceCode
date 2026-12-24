package org.infusedpvp.enchants.event;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class BookBlendEvent extends EnforcedEvent {
  private final Player player;
  
  private final ItemStack enchantOne;
  
  private final ItemStack enchantTwo;
  
  private final ItemStack blendedEnchant;
  
  public BookBlendEvent(Player player, ItemStack enchantOne, ItemStack enchantTwo, ItemStack blendedEnchant) {
    this.player = player;
    this.enchantOne = enchantOne;
    this.enchantTwo = enchantTwo;
    this.blendedEnchant = blendedEnchant;
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public ItemStack getEnchantOne() {
    return this.enchantOne;
  }
  
  public ItemStack getEnchantTwo() {
    return this.enchantTwo;
  }
  
  public ItemStack getBlendedEnchant() {
    return this.blendedEnchant;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */