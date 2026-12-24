package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Chance to regain half a heart when you receive damage.")
public class LifeEssenceEnchant extends InfusedEnchant {
  public LifeEssenceEnchant() {
    super("Life Essence", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player) || !(user instanceof Player))
      return; 
    double chance = (user.hasMetadata("luckyExtraProcs") ? 1.0D : 0.75D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (attacker.hasMetadata("santasbeardStarItem"))
      return; 
    user.setHealth(Math.min(user.getHealth() + 0.5D, user.getMaxHealth()));
    EnchantDebug.logHealthAdded((Player)user, 0.5D, "Life Essence");
    ParticleEffect.VILLAGER_HAPPY.display(user.getLocation(), 0.0F, 0.0F, 0.0F, 1.0F, 10);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */