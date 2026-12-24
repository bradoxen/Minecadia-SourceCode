package org.infusedpvp.enchants.enchant.armor.chestplates;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance to regain health when blocking with a sword.")
public class AegisEnchant extends InfusedEnchant {
  public AegisEnchant() {
    super("Aegis", MaterialList.CHESTPLATE);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if(!(user instanceof Player)) return;

    Player player = (Player)user;
    if (!player.isBlocking())
      return; 
    double chance = 2.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    double healAmount = RandomUtil.getRandDouble(1.0D, 2.0D);
    player.setHealth(Math.min(player.getHealth() + healAmount, player.getMaxHealth()));
    EnchantDebug.logHealthAdded(player, healAmount, "Aegis");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */