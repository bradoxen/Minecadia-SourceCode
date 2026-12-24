package org.infusedpvp.enchants.enchant.armor.helmets;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(description = "Bring out your inner Atlantian and live under water.")
public class AquaticEnchant extends InfusedEnchant {
  public AquaticEnchant() {
    super("Aquatic", MaterialList.HELMET);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 0), true);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removePotionEffect(PotionEffectType.WATER_BREATHING);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */