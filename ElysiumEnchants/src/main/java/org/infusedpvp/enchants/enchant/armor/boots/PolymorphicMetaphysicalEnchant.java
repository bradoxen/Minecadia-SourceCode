package org.infusedpvp.enchants.enchant.armor.boots;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "A super high chance to resist slowness and blindness being applied. At max level, you will only be affected approx. 10% of the time. Requires Metaphysical 4 enchant on item to apply.")
public class PolymorphicMetaphysicalEnchant extends InfusedEnchant {
  public PolymorphicMetaphysicalEnchant() {
    super("Polymorphic Metaphysical", MaterialList.BOOTS);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Metaphysical") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.METAPHYSICAL.getEnchant(), -1) >= 4);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.METAPHYSICAL.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */