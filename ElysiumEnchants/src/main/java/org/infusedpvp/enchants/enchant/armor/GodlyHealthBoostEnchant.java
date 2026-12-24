package org.infusedpvp.enchants.enchant.armor;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "A very large permanent increase in hearts. Requires Health Boost III enchant on item to apply.")
public class GodlyHealthBoostEnchant extends InfusedEnchant {
  public GodlyHealthBoostEnchant() {
    super("Godly Health Boost", MaterialList.ARMOR);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Health Boost") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.HEALTH_BOOST.getEnchant(), -1) >= 3);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
          if (player.hasPotionEffect(PotionEffectType.HEALTH_BOOST))
            player.removePotionEffect(PotionEffectType.HEALTH_BOOST); 
          player.addPotionEffect(new PotionEffect(PotionEffectType.HEALTH_BOOST, Integer.MAX_VALUE, enchantLevel + 2), true);
        }).runSyncLater(3L);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removePotionEffect(PotionEffectType.HEALTH_BOOST);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.HEALTH_BOOST.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */