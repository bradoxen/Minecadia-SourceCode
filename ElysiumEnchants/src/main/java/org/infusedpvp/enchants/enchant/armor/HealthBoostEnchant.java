package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Increases the wearer's total health.")
public class HealthBoostEnchant extends InfusedEnchant {
  public HealthBoostEnchant() {
    super("Health Boost", MaterialList.ARMOR);
    this.stacks = false;
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.HEALTH_BOOST, Integer.MAX_VALUE, enchantLevel - 1));
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removePotionEffect(PotionEffectType.HEALTH_BOOST);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */