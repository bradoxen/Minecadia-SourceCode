package org.infusedpvp.enchants.enchant.weapons.bows;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Arrows deal more damage depending on where you hit your target.")
public class CriticalShotEnchant extends InfusedEnchant {
  public CriticalShotEnchant() {
    super("Critical Shot", MaterialList.BOW);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Projectile))
      return; 
    if (!(target instanceof Player))
      return; 
    Projectile projectile = (Projectile)event.getDamager();
    Player shooter = (Player)projectile.getShooter();
    if (shooter.getUniqueId().equals(target.getUniqueId()))
      return; 
    double projectileY = projectile.getLocation().getY();
    double targetY = target.getLocation().getY();
    if (projectileY - targetY < 1.35D)
      return; 
    event.setDamage(event.getDamage() * RandomUtil.getRandDouble(1.0D, 2.0D));
    ParticleEffect.CRIT.display(user.getLocation(), 1.0F, 1.0F, 1.0F, 1.0F, 2);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */