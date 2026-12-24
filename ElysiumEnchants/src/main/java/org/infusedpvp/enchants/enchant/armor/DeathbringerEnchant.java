package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Chance to deal double damage.")
public class DeathbringerEnchant extends InfusedEnchant {
  public DeathbringerEnchant() {
    super("Deathbringer", MaterialList.ARMOR);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = 2.0D * enchantLevel;
    if (user.hasMetadata("silence") || target.hasMetadata("deathbringerImmune"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    event.setDamage(event.getDamage() * 1.8D);
    ParticleEffect.CRIT.display(target.getLocation(), 0.0F, 2.0F, 0.0F, 1.5F, 15);

    if(user instanceof Player)
    EnchantDebug.logDamageIncrease((Player)user, event.getDamage(), "Deathbringer");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */