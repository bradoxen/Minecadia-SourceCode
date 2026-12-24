package org.infusedpvp.enchants.enchant.weapons.bows;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to smite your enemy dealing damage and removing positive buffs.")
public class HolySmiteEnchant extends InfusedEnchant {
  private final PotionEffectType[] positiveEffects;
  
  public HolySmiteEnchant() {
    super("Holy Smite", MaterialList.BOW);
    this.positiveEffects = new PotionEffectType[] { PotionEffectType.HEAL, PotionEffectType.FIRE_RESISTANCE, PotionEffectType.DAMAGE_RESISTANCE, PotionEffectType.REGENERATION };
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof org.bukkit.entity.Player))
      return; 
    double chance = 0.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Location location = target.getLocation();
    target.getWorld().strikeLightningEffect(location);
    for (PotionEffectType effectType : this.positiveEffects) {
      if (target.hasPotionEffect(effectType) && 
        !ThreadLocalRandom.current().nextBoolean())
        target.removePotionEffect(effectType); 
    } 
    target.playEffect(EntityEffect.VILLAGER_ANGRY);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */