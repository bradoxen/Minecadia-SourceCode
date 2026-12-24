package org.infusedpvp.inventorypets.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.infusedpvp.commons.event.InfusedEvent;
import org.infusedpvp.inventorypets.pets.InventoryPet;

public class PetPreApplyEvent extends InfusedEvent implements Cancellable {
  private Player player;
  
  private InventoryPet pet;
  
  private boolean cancelled;
  
  public void setPlayer(Player player) {
    this.player = player;
  }
  
  public void setPet(InventoryPet pet) {
    this.pet = pet;
  }
  
  public void setCancelled(boolean cancelled) {
    this.cancelled = cancelled;
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public InventoryPet getPet() {
    return this.pet;
  }
  
  public boolean isCancelled() {
    return this.cancelled;
  }
  
  public PetPreApplyEvent(Player player, InventoryPet pet) {
    this.player = player;
    this.pet = pet;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */