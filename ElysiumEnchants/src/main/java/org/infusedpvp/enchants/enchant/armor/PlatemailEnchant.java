package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 2, description = "Gain damage resistance at the tradeoff of slowness.")
public class PlatemailEnchant extends InfusedEnchant {
  public PlatemailEnchant() {
    super("Platemail", MaterialList.ARMOR);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    int amplifier = 0;
    if (enchantLevel == 3)
      amplifier = 1; 
    player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, amplifier), true);
    player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, Integer.MAX_VALUE, (enchantLevel < 2) ? 1 : 0));
    player.setMetadata("platemail", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
    boolean foundEffect = false;
    int amplifier = (enchantLevel != 3) ? 1 : 0;
    for (PotionEffect potionEffect : player.getActivePotionEffects()) {
      if (potionEffect.getType().getId() != PotionEffectType.SLOW.getId())
        continue; 
      if (potionEffect.getAmplifier() == amplifier) {
        foundEffect = true;
        break;
      } 
    } 
    if (foundEffect)
      player.removePotionEffect(PotionEffectType.SLOW); 
    player.removeMetadata("platemail", Enchants.getInstance());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */