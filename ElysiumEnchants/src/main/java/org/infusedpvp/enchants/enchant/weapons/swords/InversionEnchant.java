package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Damage dealt to you has a % chance to be blocked and heal you for 1-3 HP instead.")
public class InversionEnchant extends InfusedEnchant {
  public InversionEnchant() {
    super("Inversion", MaterialList.SWORD);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    double chance = 0.25D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    event.setDamage(0.0D);
    event.setCancelled(true);
    double healAmount = RandomUtil.getRandDouble((enchantLevel >= 3) ? 2.0D : 1.0D, 3.0D);
    user.setHealth(Math.min(user.getHealth() + healAmount, user.getMaxHealth()));
    if(user instanceof Player)
    EnchantDebug.logHealthAdded((Player)user, healAmount, "Inversion");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */