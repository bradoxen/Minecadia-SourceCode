package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 2, expeditionEnchant = true, description = "Injures your attacker but does not affect your durability.")
public class SpikedEnchant extends InfusedEnchant {
  public SpikedEnchant() {
    super("Spiked", MaterialList.ARMOR);
  }
  
  public void applyDefenseEffect(LivingEntity user, final LivingEntity attacker, final int enchantLevel, EntityDamageEvent event) {
    if (attacker == null)
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = (user.hasMetadata("luckyExtraProcs") ? 5.0D : 4.0D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    final double damage = (enchantLevel == 1) ? RandomUtil.getRandDouble(0.01D, 0.45D) : RandomUtil.getRandDouble(0.45D, 0.75D);
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(new Runnable() {
          final int count = (enchantLevel == 1) ? 5 : 7;
          
          public void run() {
            for (int i = 0; i < this.count; i++)
              RunnableBuilder.bind(() -> EntityUtil.damagePlayer((Player)attacker, damage)).runSyncLater((i + RandomUtil.getRandInt(1, 3))); 
          }
        }).runSync();

    if(attacker instanceof Player)
    EnchantDebug.logDamageTaken((Player)attacker, damage, "Spiked");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */