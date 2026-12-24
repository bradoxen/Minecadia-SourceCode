package org.infusedpvp.enchants.enchant.armor.chestplates;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "A chance to heal you whenever an enemy player within 7x7 blocks is damaged by the Bleed enchantment.")
public class BloodLustEnchant extends InfusedEnchant implements Listener {
  public BloodLustEnchant() {
    super("Blood Lust", MaterialList.CHESTPLATE);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.setMetadata("bloodLust", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removeMetadata("bloodLust", Enchants.getInstance());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */