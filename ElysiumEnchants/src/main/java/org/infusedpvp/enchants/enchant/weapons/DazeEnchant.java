package org.infusedpvp.enchants.enchant.weapons;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to leave your opponent dizzy looking upwards.")
public class DazeEnchant extends InfusedEnchant {
  public DazeEnchant() {
    super("Daze", MaterialList.BOWS_RODS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof org.bukkit.entity.Player))
      return; 
    if (event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE)
      return; 
    if (!(event.getDamager() instanceof org.bukkit.entity.Projectile))
      return; 
    double chance = 1.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Location location = target.getLocation();
    location.setPitch(-90.0F);
    target.teleport(location);
    sendMessage(user, "&7{0} is now feeling dizzy!", target.getName());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */