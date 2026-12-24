package org.infusedpvp.enchants.enchant.weapons.swords;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to receive keys while grinding.")
public class JewelsEnchant extends InfusedEnchant {
  public JewelsEnchant() {
    super("Jewels", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (target instanceof org.bukkit.entity.Player)
      return; 
    double chance = 0.44D * enchantLevel;
    if (RandomUtil.getChance(chance))
      Bukkit.dispatchCommand(Bukkit.getConsoleSender(), StringUtil.format("crate givekey {0} grinding {1}", user.getName(), ThreadLocalRandom.current().nextInt(1, 3)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */