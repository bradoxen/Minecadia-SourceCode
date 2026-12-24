package org.infusedpvp.inventorypets.tasks;

import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.items.PetSocket;
import org.infusedpvp.inventorypets.pets.PetManager;
import org.infusedpvp.inventorypets.struct.ActivePet;

public class PassivePetTask extends BukkitRunnable {
  private final PetManager petRegistry;
  
  public PassivePetTask(PetManager petRegistry) {
    this.petRegistry = petRegistry;
  }
  
  public void run() {
    Iterator<ActivePet> iterator = this.petRegistry.getActivePets().iterator();
    while (iterator.hasNext()) {
      int level;
      ActivePet activePet = iterator.next();
      if (!activePet.isActive()) {
        activePet.clearData();
        iterator.remove();
        continue;
      } 
      int slot = activePet.getSlot();
      Player owner = activePet.getOwner();
      if (owner.hasMetadata("krakenPet"))
        owner.removeMetadata("krakenPet", PetsPlugin.getInstance());
      ItemStack[] armorContents = owner.getInventory().getArmorContents();
      if (slot >= 0 && slot < armorContents.length) {
        ItemStack armorItem = armorContents[slot];
        ItemStack inventoryItem = owner.getInventory().getItem(slot);
        if (PetSocket.hasSocketEquipped(armorItem) && PetSocket.getPetInSocket(armorItem) != null) {
          level = PetSocket.getPetInSocket(armorItem).getLevel();
        } else {
          level = PetsPlugin.getInstance().getPetRegistry().getLevel(inventoryItem);
        } 
      } else {
        ItemStack inventoryItem = owner.getInventory().getItem(slot);
        level = PetsPlugin.getInstance().getPetRegistry().getLevel(inventoryItem);
      } 
      if (level < 0) {
        iterator.remove();
        continue;
      } 
      if (activePet.getOwner().hasMetadata("ignorePets") || activePet.getOwner().getWorld().getName().equals("world_the_end"))
        continue; 
      activePet.getPet().applyPassiveEffect(activePet.getOwner(), level);
      if (PetSocket.hasPetInSocket(activePet.getOwner().getInventory().getItem(activePet.getSlot())))
        continue; 
      if (!ThreadLocalRandom.current().nextBoolean() || !ThreadLocalRandom.current().nextBoolean())
        continue; 
      this.petRegistry.upgradePet(activePet.getOwner(), activePet.getOwner().getInventory().getItem(activePet.getSlot()), ThreadLocalRandom.current().nextBoolean() ? 1 : 2);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */