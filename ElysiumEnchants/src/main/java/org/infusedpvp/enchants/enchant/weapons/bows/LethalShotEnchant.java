package org.infusedpvp.enchants.enchant.weapons.bows;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "High chance of headshots with projectiles to deal at least 3.5x damage up to 4.0x. Requires Critical Shot V enchant on item to apply.")
public class LethalShotEnchant extends InfusedEnchant {
  public LethalShotEnchant() {
    super("Lethal Shot", MaterialList.BOW);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Critical Shot") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.CRITICAL_SHOT.getEnchant(), -1) >= 5);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.CRITICAL_SHOT.getEnchant();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Projectile))
      return; 
    if (!(target instanceof Player))
      return; 
    double chance = 15.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Projectile projectile = (Projectile)event.getDamager();
    Player shooter = (Player)projectile.getShooter();
    if (shooter.getUniqueId().equals(target.getUniqueId()))
      return; 
    double projectileY = projectile.getLocation().getY();
    double targetY = target.getLocation().getY();
    if (projectileY - targetY < 1.35D)
      return; 
    IndicatorUtil.sendToNearbyPlayers(((Player)target).getPlayer(), target.getLocation(), 10.0D, "&6&lLethal Shot &7[" + target.getName() + "]");
    sendMessage(user, "&7{0} was hit with a headshot!", target.getName());
    event.setDamage(event.getDamage() * RandomUtil.getRandDouble(2.5D, 3.5D));
    ParticleEffect.CRIT.display(user.getLocation(), 1.0F, 1.0F, 1.0F, 1.0F, 2);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */