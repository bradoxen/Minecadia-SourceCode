package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Gives speed boost when on low health for a temporary amount of time.")
public class EnderShiftEnchant extends InfusedEnchant {
  public EnderShiftEnchant() {
    super("Ender Shift", MaterialList.HELMET_BOOTS);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (user.getHealth() > 15.0D)
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = 30.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int[] info = getInfo(enchantLevel);
    user.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, info[1] * 20, info[0]), true);
  }
  
  public int[] getInfo(int level) {
    switch (level) {
      case 2:
        return new int[] { 2, 4 };
      case 3:
        return new int[] { 2, 6 };
    } 
    return new int[] { 2, 3 };
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */