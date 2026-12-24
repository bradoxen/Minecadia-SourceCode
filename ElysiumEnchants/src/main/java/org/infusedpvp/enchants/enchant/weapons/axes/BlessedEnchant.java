package org.infusedpvp.enchants.enchant.weapons.axes;

import java.util.Arrays;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, expeditionEnchant = true, description = "A chance of removing debuffs.")
public class BlessedEnchant extends InfusedEnchant {
  private final PotionEffectType[] negativeEffects;
  
  public BlessedEnchant() {
    super("Blessed", MaterialList.AXE);
    this.negativeEffects = new PotionEffectType[] { PotionEffectType.BLINDNESS, PotionEffectType.WITHER, PotionEffectType.POISON, PotionEffectType.SLOW, PotionEffectType.HARM, PotionEffectType.SLOW_DIGGING, PotionEffectType.CONFUSION, PotionEffectType.HUNGER, PotionEffectType.WEAKNESS };
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof org.bukkit.entity.Player))
      return; 
    double chance = 1.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    RunnableBuilder.bind(() -> Arrays.stream(this.negativeEffects).forEach(user::removePotionEffect)).runSyncLater(10L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */