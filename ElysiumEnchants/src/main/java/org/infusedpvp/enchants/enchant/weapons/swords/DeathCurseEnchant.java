package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Chance to proc blindness, wither, poison and slowness against other players.")
public class DeathCurseEnchant extends InfusedEnchant {
  public DeathCurseEnchant() {
    super("Death Curse", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 0.65D : 0.5D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 3) ? 2 : (enchantLevel - 1);
    target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, time, effectLevel));
    target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, time, effectLevel));
    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time, effectLevel));
    target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, time, effectLevel));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */