package org.infusedpvp.revives.tasks;

import java.beans.ConstructorProperties;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.revives.ReviveManager;
import org.infusedpvp.revives.RevivePlugin;
import org.infusedpvp.revives.struct.PlayerDeath;

public class ReviveExpireTask extends BukkitRunnable {
   private ReviveManager reviveManager;

   public void run() {
      Logger.log(RevivePlugin.getInstance(), "Clearing revives > 2 days old.");
      Map<UUID, List<PlayerDeath>> playerDeathsMap = this.reviveManager.getPlayerDeaths();
      long currentTime = System.nanoTime();
      Iterator iterator = playerDeathsMap.entrySet().iterator();

      while(iterator.hasNext()) {
         Entry<UUID, List<PlayerDeath>> entry = (Entry)iterator.next();
         List<PlayerDeath> deaths = (List)entry.getValue();
         deaths.removeIf((playerDeath) -> {
            return currentTime >= playerDeath.getTimeOfDeath() + TimeUnit.DAYS.toNanos(2L);
         });
         if (deaths.isEmpty()) {
            iterator.remove();
         }
      }

   }

   @ConstructorProperties({"reviveManager"})
   public ReviveExpireTask(ReviveManager reviveManager) {
      this.reviveManager = reviveManager;
   }
}
