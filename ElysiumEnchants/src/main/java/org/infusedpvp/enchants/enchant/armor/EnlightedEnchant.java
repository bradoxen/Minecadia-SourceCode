package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Can heal hearts while taking damage.")
public class EnlightedEnchant extends InfusedEnchant {
  public EnlightedEnchant() {
    super("Enlighted", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player) || !(user instanceof Player))
      return; 
    double chance = (user.hasMetadata("luckyExtraProcs") ? 0.8D : 0.5D) * enchantLevel;
    if (user.hasMetadata("silence"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    if (attacker.hasMetadata("santasbeardStarItem"))
      return; 
    double healAmount = Math.min(5.0D, event.getDamage() / enchantLevel);
    user.setHealth(Math.min(user.getHealth() + healAmount, user.getMaxHealth()));
    EnchantDebug.logDamageIncrease((Player)user, healAmount, "Enlighted");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */