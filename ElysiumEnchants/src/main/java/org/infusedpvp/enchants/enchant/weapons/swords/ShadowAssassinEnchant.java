package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "The closer you are to your enemy, the more damage you deal (up to 1.875x). However, if you are more than 2 blocks away, you will deal LESS damage than normal. Requires Assassin V enchant on item to apply.")
public class ShadowAssassinEnchant extends InfusedEnchant {
  public ShadowAssassinEnchant() {
    super("Shadow Assassin", MaterialList.SWORD);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Assassin") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.ASSASSIN.getEnchant(), -1) >= 5);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if(!(user instanceof Player) || !(target instanceof Player)) return;

    double damage;
    double range = user.getLocation().distanceSquared(target.getLocation());
    if (range < 4.0D) {
      damage = event.getDamage() + 4.0D;
      EnchantDebug.logDamageIncrease((Player)user, damage, "Shadow Assassin");
    } else {
      damage = event.getDamage() - event.getDamage() * RandomUtil.getRandDouble(0.01D, 0.125D);
      EnchantDebug.logDamageReduced((Player)user, damage, "Shadow Assassin (Too Far)");
    } 
    event.setDamage(Math.max(0.0D, damage));
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.ASSASSIN.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */