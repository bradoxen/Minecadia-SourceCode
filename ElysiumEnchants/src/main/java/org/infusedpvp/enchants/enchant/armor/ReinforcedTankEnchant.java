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
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Decreases Damage from enemy axes by 2.25% per level, this enchantment is stackable. Requires Tank 4 enchant on item to apply.")
public class ReinforcedTankEnchant extends InfusedEnchant implements Listener {
  public ReinforcedTankEnchant() {
    super("Reinforced Tank", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Tank") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.TANK.getEnchant(), -1) >= 4);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.TANK.getEnchant();
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player)|| !(event.getEntity() instanceof Player)) return;

    Player damager = (Player)event.getDamager();
    Player player = (Player)event.getEntity();
    ItemStack hand = damager.getItemInHand();

    if (hand == null || !MaterialList.AXE.hasMaterial(hand.getType())) return;

    double percentage = 0.0D;
    for (ItemStack itemStack : player.getInventory().getArmorContents()) {
      if (itemStack != null && 
        itemStack.getType() != Material.AIR && 
        EnchantmentAPI.itemHasEnchantment(itemStack, "Reinforced Tank")) {
        Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(itemStack);
        int level = enchants.getOrDefault(this, -1);
        if (level != -1)
          percentage += 0.0225D; 
      } 
    } 
    event.setDamage(Math.max(0.0D, event.getDamage() - event.getDamage() * percentage));
    EnchantDebug.logDamageReduced((Player)event.getEntity(), event.getDamage(), "Reinforced Tank");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */