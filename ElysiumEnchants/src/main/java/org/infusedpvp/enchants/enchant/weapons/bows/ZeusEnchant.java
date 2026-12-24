package org.infusedpvp.enchants.enchant.weapons.bows;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Chance to smite your victim during combat.")
public class ZeusEnchant extends InfusedEnchant {
  public ZeusEnchant() {
    super("Zeus", MaterialList.BOW);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = 3.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Location location = target.getLocation();
    target.getWorld().strikeLightningEffect(location);
    for (Entity entity : target.getNearbyEntities(2.0D, 2.0D, 2.0D)) {
      if (!(entity instanceof LivingEntity))
        continue; 
      LivingEntity livingEntity = (LivingEntity)entity;
      livingEntity.damage(2.0D);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */