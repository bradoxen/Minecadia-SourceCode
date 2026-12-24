package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance to give extreme knockback to your enemy.")
public class ObliterateEnchant extends InfusedEnchant {
  public ObliterateEnchant() {
    super("Obliterate", MaterialList.WEAPONS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = 2.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    EntityUtil.pushAwayEntity(user, target, 1.5D * enchantLevel);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */