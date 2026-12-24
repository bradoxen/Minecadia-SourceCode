package org.infusedpvp.enchants.enchant.weapons;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Obtain the chance to hit through your opponents' Spectral ability upon strike.")
public class GhostbusterEnchant extends InfusedEnchant {
  public GhostbusterEnchant() {
    super("Ghostbuster", MaterialList.MELEE_WEAPONS);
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