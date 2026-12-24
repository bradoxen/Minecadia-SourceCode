package org.infusedpvp.lootbags.tasks;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.manager.HypeManager;

public class HypeChatTask extends BukkitRunnable {
  private final HypeManager hypeManager;
  
  @Getter
  private final Set<UUID> redeemed = new HashSet<>();
  private int currentTick = 0;
  
  public HypeChatTask(HypeManager hypeManager) {
    this.hypeManager = hypeManager;
  }
  
  public void run() {
    if (this.currentTick >= 10) {
      Bukkit.broadcastMessage(LootBagPlugin.hypePrefix("&cThe Hype Wave has ended!"));
      cancel();
      this.hypeManager.setHypeChatTask(null);
      return;
    } 
    this.currentTick++;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */