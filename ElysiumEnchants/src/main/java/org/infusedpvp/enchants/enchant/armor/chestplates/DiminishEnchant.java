package org.infusedpvp.enchants.enchant.armor.chestplates;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, expeditionEnchant = true, description = "When this effect procs, the next attack dealt to you cannot deal more than the (total amount of damage / 2) you took from the previous attack.")
public class DiminishEnchant extends InfusedEnchant {
  public DiminishEnchant() {
    super("Diminish", MaterialList.CHESTPLATE);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double damage = getDamage(user);
    if (damage != -1.0D) {
      double calculation = RandomUtil.getRandDouble(Math.min(0.3D, damage / 2.0D), damage / 2.0D);
      event.setDamage(calculation);
      user.removeMetadata("diminishDamage", Enchants.getInstance());
      EnchantDebug.logDamageReduced((Player)attacker, event.getDamage(), "Diminish");
      return;
    } 
    double chance = 0.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    user.setMetadata("diminishDamage", new FixedMetadataValue(Enchants.getInstance(), event.getDamage()));
  }
  
  private double getDamage(LivingEntity user) {
    if (!user.hasMetadata("diminishDamage"))
      return -1.0D; 
    return user.getMetadata("diminishDamage").get(0).asDouble();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */