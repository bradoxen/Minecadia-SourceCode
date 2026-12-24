package org.infusedpvp.enchants.enchant.weapons.swords;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "The closer you are to your enemy, the more damage you deal (up to 1.25x). However, if you are more than 2 blocks away, you will deal LESS damage than normal.")
public class AssassinEnchant extends InfusedEnchant {
  public AssassinEnchant() {
    super("Assassin", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double damage;
    double range = user.getLocation().distanceSquared(target.getLocation());
    if (range < 4.0D) {
      damage = event.getDamage() * RandomUtil.getRandDouble(1.2D, 1.45D);
      EnchantDebug.logDamageIncrease((Player)user, damage, "Assassin");
    } else {
      damage = event.getDamage() - event.getDamage() * RandomUtil.getRandDouble(0.01D, 0.125D);
      if(user instanceof Player)
      EnchantDebug.logDamageReduced((Player)user, damage, "Assassin");
    } 
    event.setDamage(Math.max(0.0D, damage));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */