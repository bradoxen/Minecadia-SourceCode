package org.infusedpvp.expeditions.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ExpeditionLeaveEvent extends Event {
  private static final HandlerList HANDLERS_LIST = new HandlerList();
  
  private final Player player;
  
  public Player getPlayer() {
    return this.player;
  }
  
  public ExpeditionLeaveEvent(Player player) {
    this.player = player;
  }
  
  public static HandlerList getHandlerList() {
    return HANDLERS_LIST;
  }
  
  public HandlerList getHandlers() {
    return HANDLERS_LIST;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */