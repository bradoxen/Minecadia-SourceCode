package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "A chance to give a burst of haste.")
public class FeatherweightEnchant extends InfusedEnchant {
  public FeatherweightEnchant() {
    super("Featherweight", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = 2.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 3) ? 2 : (enchantLevel - 1);
    user.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, time, effectLevel), true);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    double chance = 2.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 3) ? 2 : (enchantLevel - 1);
    user.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, time, effectLevel), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */