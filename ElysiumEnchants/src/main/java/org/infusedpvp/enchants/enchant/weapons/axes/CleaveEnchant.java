package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 7, expeditionEnchant = true, description = "Damages players within a radius that increases with the level of enchant.")
public class CleaveEnchant extends InfusedEnchant {
  public CleaveEnchant() {
    super("Cleave", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {

    if(!(user instanceof Player) || !(target instanceof Player)) return;

    if (user.hasMetadata("silence"))
      return; 
    double chance = 0.75D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    double radius = Math.min(enchantLevel, 5.0D);
    for (Entity entity : user.getNearbyEntities(radius, radius, radius)) {
      if (!(entity instanceof Player))
        continue; 
      Player other = (Player)entity;
      if (FactionUtil.isAlly((Player)user, other))
        continue; 
      EntityUtil.damagePlayer(other, RandomUtil.getRandDouble(1.0D, 2.0D));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */