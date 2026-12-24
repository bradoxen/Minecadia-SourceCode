package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Chance to freeze attackers during combat.")
public class IcyVeinsEnchant extends InfusedEnchant {
  public IcyVeinsEnchant() {
    super("Icy Veins", MaterialList.ARMOR);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player))
      return; 
    double chance = 0.25D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Player player = (Player)attacker;
    if (player.hasMetadata("freezeImmunity"))
      return; 
    player.setWalkSpeed(0.0F);
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> player.setWalkSpeed(0.2F)).runSyncLater(60L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */