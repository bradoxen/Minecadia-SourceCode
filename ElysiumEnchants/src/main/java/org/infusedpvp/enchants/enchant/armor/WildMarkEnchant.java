package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Increases all arrow damage dealt towards enemies.")
public class WildMarkEnchant extends InfusedEnchant {
  public WildMarkEnchant() {
    super("Wild Mark", MaterialList.ARMOR);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE)
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (!(event.getDamager() instanceof org.bukkit.entity.Arrow))
      return; 
    double chance = 1.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    event.setDamage(event.getDamage() + RandomUtil.getRandDouble(1.0D, 2.0D) * enchantLevel);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */