package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Increases EXP drops from mobs.")
public class InquisitiveEnchant extends InfusedEnchant implements Listener {
  public InquisitiveEnchant() {
    super("Inquisitive", MaterialList.SWORD);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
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
    double multiplier = level * 1.75D;
    int result = (int)Math.ceil(event.getDroppedExp() * multiplier);
    player.giveExp(result);
    event.setDroppedExp(0);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */