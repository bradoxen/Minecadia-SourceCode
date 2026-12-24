package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Chance to receive some Thanksgiving goodies.")
public class ChefEnchant extends InfusedEnchant {
  public ChefEnchant() {
    super("Chef", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof org.bukkit.entity.Player)) {
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */