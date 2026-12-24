package org.infusedpvp.enchants.enchant.weapons.bows;

import java.util.Arrays;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.enchants.util.material.MaterialUtil;

@EnchantInfo(maxLevel = 5, description = "Increased damage against armored opponents.")
public class SoulshotEnchant extends InfusedEnchant {
  public SoulshotEnchant() {
    super("Soulshot", MaterialList.BOW);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    double chance = 15.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    int armorPieces = (int)Arrays.stream(((Player)target).getInventory().getArmorContents()).filter(itemStack -> (itemStack != null && MaterialUtil.isArmor(itemStack))).count();
    if (armorPieces <= 0)
      return; 
    event.setDamage(event.getDamage() + event.getDamage() * (armorPieces / 100.0D + RandomUtil.getRandDouble(0.1D, 0.15D)));
    ParticleEffect.CRIT_MAGIC.display(user.getLocation(), 1.0F, 1.0F, 1.0F, 1.0F, 2);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */