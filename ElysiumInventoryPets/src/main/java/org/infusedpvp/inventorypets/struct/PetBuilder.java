package org.infusedpvp.inventorypets.struct;

import org.bukkit.inventory.ItemStack;
import org.infusedpvp.inventorypets.pets.InventoryPet;

public class PetBuilder {
  private final InventoryPet pet;
  
  private final int level;
  
  private final int exp;
  
  private final boolean isLeashed;
  
  private final boolean isFoundered;
  
  private final boolean isMutated;
  
  public PetBuilder(InventoryPet pet, int level, int exp, boolean isLeashed, boolean isFoundered, boolean isMutated) {
    this.pet = pet;
    this.level = level;
    this.exp = exp;
    this.isLeashed = isLeashed;
    this.isFoundered = isFoundered;
    this.isMutated = isMutated;
  }
  
  public InventoryPet getPet() {
    return this.pet;
  }
  
  public int getLevel() {
    return this.level;
  }
  
  public int getExp() {
    return this.exp;
  }
  
  public boolean isLeashed() {
    return this.isLeashed;
  }
  
  public boolean isFoundered() {
    return this.isFoundered;
  }
  
  public boolean isMutated() {
    return this.isMutated;
  }
  
  public ItemStack build() {
    return this.pet.buildPet(this.level, this.exp, this.isLeashed, this.isFoundered, this.isMutated);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */