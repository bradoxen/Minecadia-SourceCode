package org.infusedpvp.armorsets.struct.heroic;

import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

public class RainbowArmorInfo {
  private final Player player;
  
  private final HeroicArmorType armorType;
  
  private final ItemStack itemStack;
  
  public Player getPlayer() {
    return this.player;
  }
  
  public HeroicArmorType getArmorType() {
    return this.armorType;
  }
  
  public ItemStack getItemStack() {
    return this.itemStack;
  }
  
  public RainbowArmorInfo(Player player, HeroicArmorType armorType, ItemStack itemStack) {
    this.player = player;
    this.armorType = armorType;
    this.itemStack = itemStack;
  }
  
  public void update(Color color) {
    ItemMeta itemMeta = this.itemStack.getItemMeta();
    if (itemMeta instanceof LeatherArmorMeta) {
      LeatherArmorMeta leatherArmorMeta = (LeatherArmorMeta)itemMeta;
      leatherArmorMeta.setColor(color);
      this.itemStack.setItemMeta(leatherArmorMeta);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */