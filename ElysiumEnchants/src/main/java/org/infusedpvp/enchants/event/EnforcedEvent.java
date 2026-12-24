package org.infusedpvp.enchants.event;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class EnforcedEvent extends Event {
  private static final HandlerList HANDLERS = new HandlerList();
  
  public static HandlerList getHandlerList() {
    return HANDLERS;
  }
  
  public HandlerList getHandlers() {
    return HANDLERS;
  }
  
  public void call() {
    Bukkit.getServer().getPluginManager().callEvent(this);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */