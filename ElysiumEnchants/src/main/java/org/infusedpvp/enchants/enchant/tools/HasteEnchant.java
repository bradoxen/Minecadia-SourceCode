package org.infusedpvp.enchants.enchant.tools;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Allows you to swing your tools faster.")
public class HasteEnchant extends InfusedEnchant {
  public HasteEnchant() {
    super("Haste", MaterialList.PICKAXE);
  }
  
  public void applyMiscEffect(Player player, int enchantLevel, PlayerInteractEvent event) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, 100, enchantLevel - 1), true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */