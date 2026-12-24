package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Chance to slow nearby enemy players for a short period of time.")
public class PummelEnchant extends InfusedEnchant {
  public PummelEnchant() {
    super("Pummel", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(user instanceof org.bukkit.entity.Player) || !(target instanceof org.bukkit.entity.Player))
      return; 
    double chance = 1.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 2) ? 1 : (enchantLevel - 1);
    user.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time, effectLevel), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */