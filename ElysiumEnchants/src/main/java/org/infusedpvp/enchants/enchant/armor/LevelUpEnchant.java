package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to gain more XP from killing creatures and mobs.")
public class LevelUpEnchant extends InfusedEnchant {
  public LevelUpEnchant() {
    super("Levelup", MaterialList.ARMOR);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.setMetadata("levelUp", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removeMetadata("levelUp", Enchants.getInstance());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */