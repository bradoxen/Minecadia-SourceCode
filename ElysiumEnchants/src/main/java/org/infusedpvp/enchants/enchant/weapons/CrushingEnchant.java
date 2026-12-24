package org.infusedpvp.enchants.enchant.weapons;

import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to deal up to 2x damage.")
public class CrushingEnchant extends InfusedEnchant {
  public CrushingEnchant() {
    super("Crushing", MaterialList.AXE_SWORD_RODS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 0.75D : 0.5D) * enchantLevel;
    if (user.hasMetadata("silence"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    double damage = event.getDamage() * 1.75D;
    event.setDamage(damage);
    user.getWorld().playSound(user.getLocation(), Sound.SUCCESSFUL_HIT, 1.0F, 0.0F);
    ParticleEffect.CRIT.display(target.getLocation(), 0.0F, 2.0F, 0.0F, 1.5F, 10);

    if(!(user instanceof Player) || !(target instanceof Player)) return;

    IndicatorUtil.sendToNearbyPlayers((Player)target, target.getLocation(), 12.0D, StringUtil.color("&6&l* CRUSHING [&72x DMG&6&l] *"));
    EnchantDebug.logDamageIncrease((Player)user, damage, "Crushing");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */