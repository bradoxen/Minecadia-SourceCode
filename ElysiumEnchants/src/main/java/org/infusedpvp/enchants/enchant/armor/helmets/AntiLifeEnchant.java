package org.infusedpvp.enchants.enchant.armor.helmets;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 10, description = "Wither and poison damage has a chance to heal the wearer.")
public class AntiLifeEnchant extends InfusedEnchant {
  public AntiLifeEnchant() {
    super("Anti Life", MaterialList.HELMET);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (event.getCause() != EntityDamageEvent.DamageCause.WITHER && event.getCause() != EntityDamageEvent.DamageCause.POISON)
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = 5.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    double healthGain = RandomUtil.getRandDouble(0.4D, 0.8D) * enchantLevel;
    user.setHealth(Math.min(user.getHealth() + healthGain, user.getMaxHealth()));

    if(user instanceof Player)
    EnchantDebug.logHealthAdded((Player)user, healthGain, "Anti Life");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */