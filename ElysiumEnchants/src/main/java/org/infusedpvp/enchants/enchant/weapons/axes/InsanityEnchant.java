package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 8, description = "Multiplies damage against players who are wielding a sword at the time they are hit.")
public class InsanityEnchant extends InfusedEnchant {
  public InsanityEnchant() {
    super("Insanity", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (event.isCancelled())
      return; 
    if (!(target instanceof Player))
      return; 
    Player other = (Player)target;
    ItemStack itemStack = other.getItemInHand();
    if (itemStack == null || !MaterialList.SWORD.hasMaterial(itemStack.getType()))
      return; 
    double multiple = Math.min(enchantLevel * RandomUtil.getRandDouble(0.0015D, 0.01D), 0.04D);
    event.setDamage(event.getDamage() + event.getDamage() * multiple);
    if(user instanceof Player)
    EnchantDebug.logDamageIncrease((Player)user, event.getDamage(), "Insanity");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */