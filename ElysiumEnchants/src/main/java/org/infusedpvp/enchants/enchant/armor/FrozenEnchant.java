package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Can cause slowness to the attacker when attacked.")
public class FrozenEnchant extends InfusedEnchant {
  public FrozenEnchant() {
    super("Frozen", MaterialList.ARMOR);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (attacker == null)
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = 0.25D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 2) ? 1 : (enchantLevel - 1);
    attacker.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time, effectLevel));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */