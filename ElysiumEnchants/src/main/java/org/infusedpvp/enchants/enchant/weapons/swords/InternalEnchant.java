package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "Bypasses an enemy's absorption hearts and directly damages health.")
public class InternalEnchant extends InfusedEnchant {
  public InternalEnchant() {
    super("Internal", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof org.bukkit.entity.Player)) return;
    if(!RandomUtil.getChance(25)) return;

    event.setDamage(EntityDamageEvent.DamageModifier.ABSORPTION, 0.0D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */