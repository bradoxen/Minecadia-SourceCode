package org.infusedpvp.inventorypets.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.inventorypets.pets.PetManager;
import org.infusedpvp.inventorypets.struct.PetEgg;

public class PetHatchCheckTask implements Runnable {
  private final PetManager petManager;
  
  public PetHatchCheckTask(PetManager petManager) {
    this.petManager = petManager;
  }
  
  public void run() {
    Bukkit.getOnlinePlayers().forEach(player -> PetEgg.checkForEggs(player, this.petManager));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */