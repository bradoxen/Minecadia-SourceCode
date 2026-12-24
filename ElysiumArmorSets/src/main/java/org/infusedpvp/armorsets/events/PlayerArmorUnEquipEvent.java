package org.infusedpvp.armorsets.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public final class PlayerArmorUnEquipEvent extends Event {
  private static final HandlerList HANDLER_LIST = new HandlerList();
  
  private final Player player;
  
  private final ItemStack itemStack;
  
  public PlayerArmorUnEquipEvent(Player player, ItemStack itemStack) {
    this.player = player;
    this.itemStack = itemStack;
  }
  
  public static HandlerList getHandlerList() {
    return HANDLER_LIST;
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public ItemStack getItemStack() {
    return this.itemStack;
  }
  
  public HandlerList getHandlers() {
    return HANDLER_LIST;
  }
  
  public String toString() {
    return "PlayerArmorUnEquipEvent{player=" + this.player + ", itemStack=" + this.itemStack + '}';
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */