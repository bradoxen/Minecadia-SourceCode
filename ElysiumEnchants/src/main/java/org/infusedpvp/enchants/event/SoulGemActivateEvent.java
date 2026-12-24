package org.infusedpvp.enchants.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.inventory.ItemStack;

public class SoulGemActivateEvent extends EnforcedEvent implements Cancellable {
  private final Player player;
  
  private final ItemStack itemStack;
  
  private boolean cancelled;
  
  public SoulGemActivateEvent(Player player, ItemStack itemStack) {
    this.player = player;
    this.itemStack = itemStack;
  }
  
  public boolean isCancelled() {
    return this.cancelled;
  }
  
  public void setCancelled(boolean b) {
    this.cancelled = b;
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public ItemStack getItemStack() {
    return this.itemStack;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */