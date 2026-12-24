package org.infusedpvp.enchants.enchant.armor.chestplates;

import org.bukkit.Effect;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance of explosive knockback surrounding players when you are hit.")
public class BombAuraEnchant extends InfusedEnchant {
  public BombAuraEnchant() {
    super("Bomb Aura", MaterialList.CHESTPLATE);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    double chance = 0.075D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    for (int i = 0; i < 5; i++)
      user.getWorld().spigot().playEffect(user.getLocation(), Effect.EXPLOSION); 
    double range = 1.0D * enchantLevel;
    double damage = (enchantLevel <= 3) ? 1.0D : ((enchantLevel <= 6) ? 2.0D : ((enchantLevel == 7) ? 3.0D : 1.0D));
    double speed = RandomUtil.getRandDouble(1.5D, 2.0D);
    for (Entity entity : user.getNearbyEntities(range, range, range)) {
      if (!(entity instanceof Player))
        continue; 
      Player other = (Player)entity;
      if (FactionUtil.isAlly((Player)user, other))
        continue; 
      other.damage(damage);
      EntityUtil.pushAwayEntity(user, entity, speed);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */