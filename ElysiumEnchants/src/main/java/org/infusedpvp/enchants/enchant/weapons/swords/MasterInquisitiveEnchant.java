package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Massively increases EXP drops from mobs. Requires Inquisitive IV enchant on item to apply.")
public class MasterInquisitiveEnchant extends InfusedEnchant implements Listener {
  public MasterInquisitiveEnchant() {
    super("Master Inquisitive", MaterialList.SWORD);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Inquisitive") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.INQUISITIVE.getEnchant(), -1) >= 4);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDeath(EntityDeathEvent event) {
    Player player = event.getEntity().getKiller();
    if (player == null)
      return; 
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || !EnchantmentAPI.itemHasEnchantment(itemStack, this.enchantName))
      return; 
    int level = EnchantmentAPI.getEnchantments(itemStack).getOrDefault(this, -1);
    if (level == -1)
      return; 
    event.setDroppedExp((int)(event.getDroppedExp() * 3.0D * level));
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.INQUISITIVE.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */