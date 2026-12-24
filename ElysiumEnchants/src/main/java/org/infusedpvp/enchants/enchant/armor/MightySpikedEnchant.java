package org.infusedpvp.enchants.enchant.armor;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 2, description = "+50% chance per level to negate all Thorns enchantment damage. Requires Spiked 2 enchant on item to apply.")
public class MightySpikedEnchant extends InfusedEnchant {
  public MightySpikedEnchant() {
    super("Mighty Spiked", MaterialList.ARMOR);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Spiked") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.SPIKED.getEnchant(), -1) >= 2);
  }
  
  public void applyDefenseEffect(LivingEntity user, final LivingEntity attacker, final int enchantLevel, EntityDamageEvent event) {
    if (event.getCause() == EntityDamageEvent.DamageCause.THORNS) {
      double chance = 50.0D * enchantLevel;
      if (!RandomUtil.getChance(chance))
        return; 
      event.setCancelled(true);
    } else if (attacker instanceof Player) {
      double chance = 6.0D * enchantLevel;
      if (!RandomUtil.getChance(chance))
        return; 
      final double damage = (enchantLevel == 1) ? RandomUtil.getRandDouble(0.01D, 0.45D) : RandomUtil.getRandDouble(0.45D, 0.75D);
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(new Runnable() {
            final int count = (enchantLevel == 1) ? 5 : 7;
            
            public void run() {
              for (int i = 0; i < this.count; i++)
                RunnableBuilder.bind(() -> attacker.damage(damage)).runSyncLater((i + RandomUtil.getRandInt(1, 3))); 
            }
          }).runSync();
      EnchantDebug.logDamageTaken((Player)attacker, damage, "Mighty Spiked");
    } 
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.SPIKED.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */