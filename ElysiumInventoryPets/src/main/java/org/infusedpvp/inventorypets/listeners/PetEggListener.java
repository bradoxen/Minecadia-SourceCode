package org.infusedpvp.inventorypets.listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.inventorypets.pets.PetManager;
import org.infusedpvp.inventorypets.struct.PetEgg;

public class PetEggListener implements Listener {
  private final PetManager petSystem;
  
  public PetEggListener(PetManager petSystem) {
    this.petSystem = petSystem;
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onClickEgg(InventoryClickEvent event) {
    if (event.getClickedInventory() == null || event.getClickedInventory().getType() != InventoryType.PLAYER)
      return; 
    if (!PetEgg.isEgg(event.getCurrentItem()))
      return; 
    Player player = (Player)event.getWhoClicked();
    PetEgg petEgg = this.petSystem.getEgg(player, event.getSlot());
    if (petEgg == null)
      return; 
    if (event.getCursor() != null && event.getCursor().getType() != Material.AIR) {
      player.sendMessage(this.petSystem.prefix("&CYour cursor slot must be empty to move this pet egg!"));
      event.setCancelled(true);
      return;
    } 
    try {
      petEgg.setHatching(false);
      ItemStack newItem = petEgg.getItem().clone();
      if (newItem != null && newItem.getType() != Material.AIR) {
        event.setCurrentItem(newItem);
      } else {
        player.sendMessage("There was an issue with the pet egg item.");
        event.setCancelled(true);
        return;
      } 
      this.petSystem.getHatching().remove(petEgg);
    } catch (Exception e) {
      player.sendMessage("An error occurred while processing the pet egg click.");
      e.printStackTrace();
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onClickEggs(InventoryClickEvent event) {
    RunnableBuilder.bind(() -> PetEgg.checkForEggs((Player)event.getWhoClicked(), this.petSystem)).runAsync();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */