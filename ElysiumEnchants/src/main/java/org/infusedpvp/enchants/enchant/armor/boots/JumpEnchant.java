package org.infusedpvp.enchants.enchant.armor.boots;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Become a frog and leap for the stars.")
public class JumpEnchant extends InfusedEnchant {
  public JumpEnchant() {
    super("Jump", MaterialList.BOOTS);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, Integer.MAX_VALUE, enchantLevel - 1), true);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removePotionEffect(PotionEffectType.JUMP);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */