package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Deal more damage to your opponent when you are on low health.")
public class EnforcerEnchant extends InfusedEnchant {
  public EnforcerEnchant() {
    super("Enforcer", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (event.isCancelled())
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (!(target instanceof Player))
      return; 
    double currentPlayerHealthThreshold = user.getHealth() / user.getMaxHealth();
    double multiplier = 0.0D;
    if (currentPlayerHealthThreshold >= 0.75D) {
      multiplier += 1.05D;
    } else if (currentPlayerHealthThreshold <= 0.74D && currentPlayerHealthThreshold >= 0.5D) {
      multiplier += 1.1D;
    } else if (currentPlayerHealthThreshold <= 0.25D && currentPlayerHealthThreshold >= 0.49D) {
      multiplier += 1.15D;
    } else {
      multiplier += 1.2D;
    } 
    event.setDamage(event.getDamage() * multiplier);
    if(user instanceof Player)
    EnchantDebug.logDamageIncrease((Player)user, event.getDamage(), "Enforcer");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */