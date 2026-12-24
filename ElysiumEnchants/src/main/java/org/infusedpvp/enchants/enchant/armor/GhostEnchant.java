package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Invisible to /near lookups while in friendly territory depending on level of enchantment.")
public class GhostEnchant extends InfusedEnchant {
  public GhostEnchant() {
    super("Ghost", MaterialList.ARMOR);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.setMetadata("GHOST", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removeMetadata("GHOST", Enchants.getInstance());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */