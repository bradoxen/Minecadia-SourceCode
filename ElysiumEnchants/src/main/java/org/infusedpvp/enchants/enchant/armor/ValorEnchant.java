package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Reduces incoming damage while wielding a sword by up to 22.5%.")
public class ValorEnchant extends InfusedEnchant {
  public ValorEnchant() {
    super("Valor", MaterialList.ARMOR);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = (user.hasMetadata("luckyExtraProcs") ? 1.6D : 1.2D) * enchantLevel;
    if (!RandomUtil.getChance(chance) || !(user instanceof Player)) return;

    if (user.hasMetadata("silence")) return;

    Player player = (Player) user;

    if (player.getItemInHand() == null || !MaterialList.SWORD.hasMaterial(player.getItemInHand().getType()))
      return; 
    double reduction = RandomUtil.getRandDouble(0.01D, 0.225D);
    if (reduction >= 0.125D)
      reduction -= 0.05D; 
    double damage = Math.max(0.0D, event.getDamage() - event.getDamage() * reduction);
    event.setDamage(damage);
    EnchantDebug.logDamageReduced(player, damage, "Valor");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */