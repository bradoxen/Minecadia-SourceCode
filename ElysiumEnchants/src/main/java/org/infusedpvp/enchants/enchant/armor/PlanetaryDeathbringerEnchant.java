package org.infusedpvp.enchants.enchant.armor;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "An increased chance to deal 2.5x damage. Requires Deathbringer III enchant on item to apply.")
public class PlanetaryDeathbringerEnchant extends InfusedEnchant {
  public PlanetaryDeathbringerEnchant() {
    super("Planetary Deathbringer", MaterialList.ARMOR);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Deathbringer") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.DEATHBRINGER.getEnchant(), -1) >= 3);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = (2 * enchantLevel);
    if (target.hasMetadata("deathbringerImmune"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    double damage = event.getDamage() * 2.3D;
    event.setDamage(damage);
    ParticleEffect.CRIT.display(target.getLocation(), 0.0F, 2.0F, 0.0F, 1.5F, 30);
    if(user instanceof Player)
    EnchantDebug.logDamageIncrease((Player)user, damage, "Planetary Deathbringer");
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.DEATHBRINGER.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */