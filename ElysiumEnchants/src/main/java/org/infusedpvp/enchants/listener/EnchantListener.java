package org.infusedpvp.enchants.listener;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import com.rit.sucy.service.ENameParser;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;

public class EnchantListener implements Listener {
  @EventHandler(priority = EventPriority.MONITOR)
  public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    RunnableBuilder.bind(() -> {
          if (!player.isDead() && player.isOnline()) {
            player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
            getValidEnchantments(Arrays.asList(player.getInventory().getArmorContents())).forEach((enchant, level) -> enchant.applyUnequipEffect(player, level));
            RunnableBuilder.bind(() -> getValidEnchantments(Arrays.asList(player.getInventory().getArmorContents())).forEach((enchant, level) -> enchant.applyEquipEffect(player, level))).runSyncLater(8L);
          } 
        }).runSyncLater(2L);
  }
  
  private Map<CustomEnchantment, Integer> getValidEnchantments(List<ItemStack> items) {
    Map<CustomEnchantment, Integer> validEnchantments = new HashMap<>();
    for (ItemStack item : items) {
      if (item == null || item.getType() == Material.AIR)
        continue; 
      ItemMeta meta = item.getItemMeta();
      if (meta == null || !meta.hasLore())
        continue; 
      for (String lore : meta.getLore()) {
        CustomEnchantment enchant = getCustomEnchantment(lore);
        boolean healthBoost = (enchant instanceof org.infusedpvp.enchants.enchant.armor.HealthBoostEnchant || enchant instanceof org.infusedpvp.enchants.enchant.armor.GodlyHealthBoostEnchant);
        if (enchant != null) {
          int level = getEnchantmentLevel(lore);
          if (level > 0) {
            if (healthBoost) {
              validEnchantments.put(enchant, level);
              continue;
            } 
            validEnchantments.merge(enchant, level, Integer::sum);
          } 
        } 
      } 
    } 
    return validEnchantments;
  }
  
  private CustomEnchantment getCustomEnchantment(String lore) {
    String name = ENameParser.parseName(lore);
    return (name != null && EnchantmentAPI.isRegistered(name)) ? EnchantmentAPI.getEnchantment(name) : null;
  }
  
  private int getEnchantmentLevel(String lore) {
    return ENameParser.parseLevel(lore);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */