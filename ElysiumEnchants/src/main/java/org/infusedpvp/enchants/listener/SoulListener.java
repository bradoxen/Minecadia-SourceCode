package org.infusedpvp.enchants.listener;

import org.bukkit.EntityEffect;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.souls.SoulGem;

public class SoulListener implements Listener {
  @EventHandler(priority = EventPriority.MONITOR)
  public void onDeath(PlayerDeathEvent event) {
    Player player = event.getEntity();
    if (!SoulGem.isSoulMode(player))
      return; 
    SoulGem.toggleSoulMode(player, false);
    player.sendMessage(Enchants.prefix("Your &5&lSoul Mode&7 has been &cdisabled&7 due to dying."));
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onClick(InventoryClickEvent event) {
    if (!(event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory))
      return; 
    if (event.getClick() != ClickType.LEFT)
      return; 
    ItemStack cursor = event.getCursor();
    ItemStack clicked = event.getCurrentItem();
    if (!SoulGem.isSoulGem(cursor) || !SoulGem.isSoulGem(clicked))
      return; 
    event.setCancelled(true);
    Player player = (Player)event.getWhoClicked();
    event.setCurrentItem(SoulGem.getSoulGem(SoulGem.getSoulAmount(cursor) * cursor.getAmount() + SoulGem.getSoulAmount(clicked) * clicked.getAmount()));
    player.setItemOnCursor(null);
    player.updateInventory();
    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
    player.playEffect(EntityEffect.VILLAGER_HAPPY);
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onInteract(PlayerInteractEvent event) {
    if (!event.hasItem())
      return; 
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (!SoulGem.isSoulGem(itemStack))
      return; 
    event.setCancelled(true);
    SoulGem.toggleSoulMode(player, true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */