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
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, expeditionEnchant = true, description = "Decreases damage from enemy swords by 1.85% per level, this enchantment is stackable.")
public class ArmoredEnchant extends InfusedEnchant implements Listener {
  public ArmoredEnchant() {
    super("Armored", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player))
      return; 
    Player damager = (Player)event.getDamager();
    ItemStack hand = damager.getItemInHand();
    if (hand == null || !MaterialList.SWORD.hasMaterial(hand.getType()))
      return; 
    double percentage = 0.0D;
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    for (ItemStack itemStack : player.getInventory().getArmorContents()) {
      if (itemStack != null && 
        itemStack.getType() != Material.AIR && 
        EnchantmentAPI.itemHasEnchantment(itemStack, "Armored")) {
        int level = EnchantmentAPI.getEnchantments(itemStack).getOrDefault(this, -1);
        if (level != -1)
          percentage += 0.0185D * level; 
      } 
    } 
    if (player.hasMetadata("silence"))
      percentage /= 2.0D; 
    event.setDamage(event.getDamage() - event.getDamage() * percentage);
    EnchantDebug.logDamageReduced((Player)event.getEntity(), event.getDamage(), "Armored");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */