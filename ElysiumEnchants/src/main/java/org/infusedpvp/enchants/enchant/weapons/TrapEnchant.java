package org.infusedpvp.enchants.enchant.weapons;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "A chance to give a buffed slowness effect.")
public class TrapEnchant extends InfusedEnchant {
  public TrapEnchant() {
    super("Trap", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof org.bukkit.entity.Player))
      return; 
    double chance = 2.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (target.hasMetadata("metaphysicalEnchant")) {
      int metaphysicalLevel = target.getMetadata("metaphysicalEnchant").get(0).asInt();
      double metaphysicalChance = metaphysicalLevel * 0.025D;
      if (RandomUtil.getChance(metaphysicalChance)) {
        target.sendMessage(Enchants.prefix("&c&l* {0} &7has been blocked due to your &fMetaphysical&7!", this.enchantName));
        return;
      } 
    } 
    if (target.hasMetadata("HmetaphysicalEnchant")) {
      int HmetaphysicalLevel = target.getMetadata("HmetaphysicalEnchant").get(0).asInt();
      double HmetaphysicalChance = HmetaphysicalLevel * 0.065D;
      if (RandomUtil.getChance(HmetaphysicalChance)) {
        target.sendMessage(Enchants.prefix("&c&l* {0} &7has been blocked due to your &fPolymorphic Metaphysical&7!", this.enchantName));
        return;
      } 
    } 
    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time, 2), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */