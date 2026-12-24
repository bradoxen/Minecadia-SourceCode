package org.infusedpvp.inventorypets.events;

import org.bukkit.entity.Player;
import org.infusedpvp.commons.event.InfusedEvent;
import org.infusedpvp.inventorypets.pets.InventoryPet;

public class PetApplyActiveEvent extends InfusedEvent {
  private final Player player;
  
  private final InventoryPet pet;
  
  public Player getPlayer() {
    return this.player;
  }
  
  public InventoryPet getPet() {
    return this.pet;
  }
  
  public PetApplyActiveEvent(Player player, InventoryPet pet) {
    this.player = player;
    this.pet = pet;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */