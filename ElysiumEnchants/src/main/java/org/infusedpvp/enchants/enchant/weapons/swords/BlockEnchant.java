package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Blocking with your sword will increase your resistance.")
public class BlockEnchant extends InfusedEnchant {
  public BlockEnchant() {
    super("Block", MaterialList.SWORD);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if(!(user instanceof Player)) return;

    if (user.hasMetadata("silence"))
      return; 
    double chance = 1.25D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (!((Player)user).isBlocking()) {
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */