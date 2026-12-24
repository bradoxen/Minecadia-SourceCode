package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Heals health over time whenever damaged.")
public class AngelicEnchant extends InfusedEnchant {
  public AngelicEnchant() {
    super("Angelic", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(user instanceof Player) || !(attacker instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = (user.hasMetadata("luckyExtraProcs") ? 0.5D : 0.425D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    if (attacker.hasMetadata("santasbeardStarItem"))
      return; 
    double healthGain = RandomUtil.getRandDouble(0.2D, 0.5D) * enchantLevel;
    user.setHealth(Math.min(user.getHealth() + healthGain, user.getMaxHealth()));
    EnchantDebug.logHealthAdded((Player)user, healthGain, "Angelic");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */