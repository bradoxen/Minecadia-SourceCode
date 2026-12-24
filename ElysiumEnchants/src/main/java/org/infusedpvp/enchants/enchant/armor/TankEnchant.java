package org.infusedpvp.enchants.enchant.armor;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Decreases damage from enemy axes by 1.85% per level, this enchantment is stackable.")
public class TankEnchant extends InfusedEnchant implements Listener {
  public TankEnchant() {
    super("Tank", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
      return; 
    Player damager = (Player)event.getDamager();
    ItemStack hand = damager.getItemInHand();
    if (hand == null || !MaterialList.AXE.hasMaterial(hand.getType()))
      return; 
    double percentage = 0.0D;
    Player player = (Player)event.getEntity();
    for (ItemStack itemStack : player.getInventory().getArmorContents()) {
      if (itemStack != null && 
        itemStack.getType() != Material.AIR && 
        EnchantmentAPI.itemHasEnchantment(itemStack, "Tank") && 
        !EnchantmentAPI.itemHasEnchantment(itemStack, "Reinforced Tank")) {
        Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(itemStack);
        int level = enchants.getOrDefault(this, -1);
        if (level != -1)
          percentage += 0.0185D; 
      } 
    } 
    if (player.hasMetadata("silence"))
      percentage /= 2.0D; 
    event.setDamage(Math.max(0.0D, event.getDamage() - event.getDamage() * percentage));
    EnchantDebug.logDamageReduced((Player)event.getEntity(), event.getDamage(), "Tank");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */