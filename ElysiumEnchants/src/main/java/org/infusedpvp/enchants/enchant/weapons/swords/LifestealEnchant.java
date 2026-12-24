package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance of regaining health when attacking a player.")
public class LifestealEnchant extends InfusedEnchant {
  public LifestealEnchant() {
    super("Lifesteal", MaterialList.SWORD_RODS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (target instanceof Player && target.hasMetadata("necromancerMask"))
      return; 
    double chance = 0.4D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    double healthGain = RandomUtil.getRandDouble(0.5D, 0.8D) * enchantLevel;
    user.setHealth(Math.min(user.getHealth() + healthGain, user.getMaxHealth()));

    if(user instanceof Player)
    EnchantDebug.logHealthAdded((Player)user, healthGain, "Lifesteal");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */