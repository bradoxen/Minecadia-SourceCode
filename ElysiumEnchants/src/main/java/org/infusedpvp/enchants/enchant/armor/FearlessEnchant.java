package org.infusedpvp.enchants.enchant.armor;

import java.util.Arrays;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance to dispel all debuffs when you take damage.")
public class FearlessEnchant extends InfusedEnchant {
  private final PotionEffectType[] negativeEffects;
  
  public FearlessEnchant() {
    super("Fearless", MaterialList.ARMOR);
    this.stacks = true;
    this.negativeEffects = new PotionEffectType[] { PotionEffectType.BLINDNESS, PotionEffectType.WITHER, PotionEffectType.POISON, PotionEffectType.SLOW, PotionEffectType.HARM, PotionEffectType.SLOW_DIGGING, PotionEffectType.CONFUSION, PotionEffectType.HUNGER, PotionEffectType.WEAKNESS };
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    double chance = 0.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Arrays.stream(this.negativeEffects).findAny().ifPresent(user::removePotionEffect);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */