package org.infusedpvp.enchants.enchant.weapons;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSetRegistry;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Deal more damage to enemies wearing an Armor Set. Does not apply when the weapon is part of an Armor Set.")
public class KingslayerEnchant extends InfusedEnchant {
  public KingslayerEnchant() {
    super("Kingslayer", MaterialList.MELEE_WEAPONS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    ArmorSetRegistry armorSetRegistry = ArmorSetPlugin.getInstance().getArmorSetRegistry();
    if (armorSetRegistry.hasActiveSet((Player)target)) {
      ItemStack itemStack = ((Player)user).getItemInHand();
      if (itemStack != null && itemStack.getType() != Material.AIR && armorSetRegistry.getByItem(itemStack) != null)
        return; 
      double dmgMultiplier = 1.0D + 0.02D * enchantLevel;
      event.setDamage(event.getDamage() * dmgMultiplier);

      if(user instanceof Player)
      EnchantDebug.logDamageIncrease((Player)user, event.getDamage(), "Kingslayer");
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */