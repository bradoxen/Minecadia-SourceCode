package org.infusedpvp.enchants.enchant.weapons.swords;

import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Active soul enchantment. This gives you a chance to block an enemy players Rocket Escape and Guided Rocket Escape from activating.")
public class SabotageEnchant extends InfusedEnchant {
  public SabotageEnchant() {
    super("Sabotage", MaterialList.SWORD);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */