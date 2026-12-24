package org.infusedpvp.enchants.enchant.armor;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "High chance of healing lots of HP while taking damage. Requires Enlightened III enchant on item to apply.")
public class DivineEnlightedEnchant extends InfusedEnchant {
  public DivineEnlightedEnchant() {
    super("Divine Enlighted", MaterialList.ARMOR);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Enlighted") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.ENLIGHTED.getEnchant(), -1) >= 3);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.ENLIGHTED.getEnchant();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player) || !(user instanceof Player))
      return; 
    double chance = 1.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (attacker.hasMetadata("santasbeardStarItem"))
      return; 
    double healAmount = Math.min(5.0D, event.getDamage() / enchantLevel);
    if (RandomUtil.getChance(RandomUtil.getRandDouble(0.0D, 100.0D)))
      healAmount *= RandomUtil.getRandDouble(1.25D, 2.0D); 
    user.setHealth(Math.min(user.getHealth() + healAmount, user.getMaxHealth()));
    EnchantDebug.logDamageIncrease((Player)user, healAmount, "Divine Enlighted");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */