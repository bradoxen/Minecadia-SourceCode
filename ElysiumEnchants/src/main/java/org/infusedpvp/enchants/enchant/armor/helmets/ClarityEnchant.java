package org.infusedpvp.enchants.enchant.armor.helmets;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Immune to Blindness up to level of clarity enchantment.")
public class ClarityEnchant extends InfusedEnchant {
  public ClarityEnchant() {
    super("Clarity", MaterialList.HELMET);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    removeBlindness(user, enchantLevel);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    removeBlindness(user, enchantLevel);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    removeBlindness(player, enchantLevel);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    removeBlindness(player, enchantLevel);
  }
  
  private void removeBlindness(LivingEntity user, int enchantLevel) {
    PotionEffect blindness = user.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType().getId() == PotionEffectType.BLINDNESS.getId())).findFirst().orElse(null);
    if (blindness == null || blindness.getAmplifier() + 1 > enchantLevel)
      return; 
    user.removePotionEffect(PotionEffectType.BLINDNESS);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */