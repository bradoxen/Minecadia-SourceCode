package org.infusedpvp.inventorypets.struct;

import java.beans.ConstructorProperties;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.items.PetSocket;
import org.infusedpvp.inventorypets.pets.InventoryPet;

public class ActivePet {
  private final Player owner;
  
  private final InventoryPet pet;
  
  private final int slot;
  
  public Player getOwner() {
    return this.owner;
  }
  
  public InventoryPet getPet() {
    return this.pet;
  }
  
  public int getSlot() {
    return this.slot;
  }
  
  @ConstructorProperties({"owner", "pet", "slot"})
  public ActivePet(Player owner, InventoryPet pet, int slot) {
    this.owner = owner;
    this.pet = pet;
    this.slot = slot;
  }
  
  public boolean isActive() {
    int slot = this.slot;
    Player owner = this.owner;
    boolean isActive = false;
    if (owner != null && !owner.isDead() && owner.isOnline()) {
      ItemStack[] inventoryContents = owner.getInventory().getContents();
      ItemStack[] armorContents = owner.getInventory().getArmorContents();
      boolean isInventoryActive = false;
      boolean isArmorActive = false;
      if (slot >= 0 && slot < inventoryContents.length)
        isInventoryActive = PetsPlugin.getInstance().getPetRegistry().isPet(inventoryContents[slot]); 
      if (slot >= 0 && slot < armorContents.length)
        isArmorActive = (PetSocket.hasSocketEquipped(armorContents[slot]) && PetSocket.getPetInSocket(armorContents[slot]) != null); 
      isActive = (isInventoryActive || isArmorActive);
    } 
    return isActive;
  }
  
  public void clearData() {}
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */