package org.infusedpvp.modules.modules.types;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.struct.CustomSound;

@ModuleInfo(getInternalName = "STACKED_POTS")
public class StackedPotsModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onInteract(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    if (!event.hasItem())
      return; 
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || itemStack.getType() != Material.POTION)
      return; 
    if (itemStack.getAmount() <= 1)
      return; 
    Potion potion = Potion.fromItemStack(itemStack);
    if (!potion.isSplash())
      return; 
    event.setCancelled(true);
    int amount = itemStack.getAmount();
    if (amount <= 1)
      return; 
    for (int i = 0; i < (player.getInventory().getContents()).length; i++) {
      ItemStack stack = player.getInventory().getContents()[i];
      if (stack == null || stack.getType() == Material.AIR) {
        if (amount <= 1)
          break; 
        amount--;
        player.getInventory().setItem(i, potion.toItemStack(1));
      } 
    } 
    itemStack.setAmount(amount);
    player.setItemInHand(itemStack);
    player.updateInventory();
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
  public void onClick(InventoryClickEvent event) {
    ItemStack itemStack = event.getCurrentItem();
    if (itemStack == null || itemStack.getType() != Material.POTION)
      return; 
    ItemStack cursor = event.getCursor();
    if (cursor == null || cursor.getType() != Material.POTION)
      return; 
    if (itemStack.getAmount() > 1 || cursor.getAmount() > 1) {
      event.setCancelled(true);
      Player player = (Player)event.getWhoClicked();
      CustomSound sounds = CustomSound.BREAK;
      player.sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot stack potions together."));
      player.updateInventory();
      PlayerUtils.playSound(player, sounds.getSound(), sounds.getPitch());
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */