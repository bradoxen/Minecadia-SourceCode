package org.infusedpvp.enchants.enchant.armor.boots;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Super jump but does not negate fall damage.")
public class AntiGravityEnchant extends InfusedEnchant {
  public AntiGravityEnchant() {
    super("Anti Gravity", MaterialList.BOOTS);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    if (player.hasPotionEffect(PotionEffectType.JUMP)) {
      player.removePotionEffect(PotionEffectType.JUMP);
    }
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    int effectLevel = (enchantLevel == 1) ? 3 : ((enchantLevel == 2) ? 4 : ((enchantLevel == 3) ? 5 : 3));
    player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, Integer.MAX_VALUE, effectLevel), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */