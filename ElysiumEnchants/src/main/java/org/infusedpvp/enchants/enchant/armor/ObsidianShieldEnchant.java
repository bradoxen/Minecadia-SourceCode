package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(description = "Gives permanent fire resistance.")
public class ObsidianShieldEnchant extends InfusedEnchant {
  public ObsidianShieldEnchant() {
    super("Obsidian Shield", MaterialList.ARMOR);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, enchantLevel - 1), true);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */