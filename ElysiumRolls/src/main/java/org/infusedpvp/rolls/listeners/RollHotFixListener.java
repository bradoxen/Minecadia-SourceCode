package org.infusedpvp.rolls.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.rolls.RollPlugin;
import org.infusedpvp.rolls.struct.RollType;

public class RollHotFixListener implements Listener {
   @EventHandler(
      priority = EventPriority.LOW
   )
   public void onPlace(BlockPlaceEvent event) {
      ItemStack hand = event.getItemInHand();
      if (RollType.isRollTicket(hand)) {
         event.getPlayer().sendMessage(RollPlugin.prefix("&cYou cannot place roll tickets!"));
         event.setCancelled(true);
      }
   }
}
