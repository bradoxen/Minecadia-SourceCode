package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Heals much more HP at a greatly increased rate compared to normal Lifesteal. Requires Lifesteal V on item to apply. Once applied, this enchantment can only be extracted with Heroic black scrolls")
public class DemonicLifestealEnchant extends InfusedEnchant {
  public DemonicLifestealEnchant() {
    super("Demonic Lifesteal", MaterialList.SWORD);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Lifesteal") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.LIFESTEAL.getEnchant(), -1) >= 5);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (target.hasMetadata("necromancerMask"))
      return; 
    double chance = 1.3D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    double healthGain = 1.0D + RandomUtil.getRandDouble(1.0D, 1.5D) * enchantLevel;
    user.setHealth(Math.min(user.getHealth() + healthGain, user.getMaxHealth()));
    if(user instanceof Player)
    EnchantDebug.logHealthAdded((Player)user, healthGain, "Demonic Lifesteal");
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.LIFESTEAL.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */