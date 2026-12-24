package org.infusedpvp.enchants.enchant.weapons.bows;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Chance to immobilize your target when they are hit.")
public class EntangleEnchant extends InfusedEnchant {
  public EntangleEnchant() {
    super("Entangle", MaterialList.BOW);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    double chance = 1.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Player player = (Player)target;
    if (!player.hasMetadata("freezeImmunity")) {
      player.setWalkSpeed(0.0F);
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> player.setWalkSpeed(0.2F)).runSyncLater(60L);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */