package org.infusedpvp.inventorypets.tasks;

import java.util.Iterator;
import org.infusedpvp.inventorypets.pets.PetManager;
import org.infusedpvp.inventorypets.struct.PetEgg;

public class PetHatchTask implements Runnable {
  private final PetManager petSystem;
  
  public PetHatchTask(PetManager petSystem) {
    this.petSystem = petSystem;
  }
  
  public void run() {
    Iterator<PetEgg> it = this.petSystem.getHatching().iterator();
    while (it.hasNext()) {
      PetEgg petEgg = it.next();
      if (petEgg.isActive() && 
        !petEgg.update())
        continue; 
      it.remove();
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */