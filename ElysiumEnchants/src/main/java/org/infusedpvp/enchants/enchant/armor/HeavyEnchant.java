package org.infusedpvp.enchants.enchant.armor;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Decreases damage from enemy bows by 2% per level, this enchantment is stackable.")
public class HeavyEnchant extends InfusedEnchant implements Listener {
  public HeavyEnchant() {
    super("Heavy", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof org.bukkit.entity.Arrow))
      return; 
    if (!(event.getEntity() instanceof Player))
      return; 
    double percentage = 0.0D;
    Player player = (Player)event.getEntity();
    for (ItemStack itemStack : player.getInventory().getArmorContents()) {
      if (itemStack != null && 
        itemStack.getType() != Material.AIR && 
        EnchantmentAPI.itemHasEnchantment(itemStack, "Heavy")) {
        int level = EnchantmentAPI.getEnchantments(itemStack).getOrDefault(this, -1);
        if (level != -1)
          percentage += 0.02D * level; 
      } 
    } 
    event.setDamage(event.getDamage() - event.getDamage() * percentage);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */