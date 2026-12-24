package org.infusedpvp.enchants.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.item.crystals.SlotCrystal;
import org.infusedpvp.enchants.util.material.MaterialList;

public class SlotListener implements Listener {
  @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
  public void onClickCheckSlots(InventoryClickEvent event) {
    if (!(event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory))
      return; 
    ItemStack itemStack = event.getCurrentItem();
    if (itemStack == null || !MaterialList.EVERYTHING.hasMaterial(itemStack.getType()))
      return; 
    SlotCrystal.get().giveSlots(itemStack);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */