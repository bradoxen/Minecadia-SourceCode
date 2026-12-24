package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "When at low HP, you will receive a damage resistance buff.")
public class ReinforcedEnchant extends InfusedEnchant {
  public ReinforcedEnchant() {
    super("Reinforced", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (user.getHealth() > 10.0D)
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = 1.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 2) ? 1 : (enchantLevel - 1);
    user.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, time, effectLevel), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */