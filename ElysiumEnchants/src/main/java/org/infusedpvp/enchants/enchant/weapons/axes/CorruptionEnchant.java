package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.enchants.util.task.BleedTask;

@EnchantInfo(maxLevel = 5, description = "Chance to give weakness and bleeding effect to your enemy.")
public class CorruptionEnchant extends InfusedEnchant {
  public CorruptionEnchant() {
    super("Corruption", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(user instanceof Player) || !(target instanceof Player))
      return; 
    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 0.6D : 0.5D) * enchantLevel;
    if (user.hasMetadata("silence"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 2) ? 1 : (enchantLevel - 1);
    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time, effectLevel), true);


    new BleedTask((Player)target, RandomUtil.getRandInt(5, 6 * enchantLevel)).runTaskTimer(Enchants.getInstance(), 20L, 27L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */