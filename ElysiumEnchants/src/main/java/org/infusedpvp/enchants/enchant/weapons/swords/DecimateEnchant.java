package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 8, expeditionEnchant = true, description = "Deal additional damage to creatures and bosses.")
public class DecimateEnchant extends InfusedEnchant {
  public DecimateEnchant() {
    super("Decimate", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!target.hasMetadata("expoMob"))
      return; 
    event.setDamage(event.getDamage() + event.getDamage() * enchantLevel * 0.1D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */