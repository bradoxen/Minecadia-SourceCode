package org.infusedpvp.enchants.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.item.ApplicableItem;

public class ApplicableItemApplyEvent extends EnforcedEvent {
  private final Player player;
  
  private final ApplicableItem applicableItem;
  
  private final ItemStack cursor;
  
  private final ItemStack current;
  
  public ApplicableItemApplyEvent(Player player, ApplicableItem applicableItem, ItemStack cursor, ItemStack current) {
    this.player = player;
    this.applicableItem = applicableItem;
    this.cursor = cursor;
    this.current = current;
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public ApplicableItem getApplicableItem() {
    return this.applicableItem;
  }
  
  public ItemStack getCursor() {
    return this.cursor;
  }
  
  public HandlerList getHandlers() {
    return super.getHandlers();
  }
  
  public ItemStack getCurrent() {
    return this.current;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */