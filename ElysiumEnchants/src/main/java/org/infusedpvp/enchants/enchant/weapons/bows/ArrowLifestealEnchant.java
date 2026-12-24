package org.infusedpvp.enchants.enchant.weapons.bows;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "A chance to steal health from opponent while fighting.")
public class ArrowLifestealEnchant extends InfusedEnchant {
  public ArrowLifestealEnchant() {
    super("Arrow Lifesteal", MaterialList.BOW);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = 3.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    double healthGain = event.getDamage() + RandomUtil.getRandDouble(0.1D, 1.0D) * enchantLevel;
    user.setHealth(Math.min(user.getHealth() + healthGain, user.getMaxHealth()));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */