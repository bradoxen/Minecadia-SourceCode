package org.infusedpvp.modules.struct;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.tasks.GiveawayTask;

public class GiveawayManager {
  public void setActiveGiveaways(List<GiveawayTask> activeGiveaways) {
    this.activeGiveaways = activeGiveaways;
  }
  
  public List<GiveawayTask> getActiveGiveaways() {
    return this.activeGiveaways;
  }
  
  private List<GiveawayTask> activeGiveaways = new ArrayList<>();
  
  public static GiveawayManager getInstance() {
    return ModulesPlugin.getInstance().getGiveawayManager();
  }
  
  public GiveawayTask getByName(String str) {
    return this.activeGiveaways.stream().filter(giveawayTask -> str.equalsIgnoreCase(giveawayTask.getIdentifier())).findFirst().orElse(null);
  }
  
  public void createGiveaway(Player hoster, ItemStack item, int time, String internalName) {
    GiveawayTask task = new GiveawayTask(hoster, item, time, internalName);
    this.activeGiveaways.add(task);
    task.runTaskTimer(ModulesPlugin.getInstance(), 0L, 20L);
  }
  
  public void cancelGiveaway(GiveawayTask task) {
    task.cancel();
    this.activeGiveaways.remove(task);
  }
  
  public void addGiveaway(GiveawayTask task) {
    this.activeGiveaways.add(task);
    task.runTaskTimerAsynchronously(ModulesPlugin.getInstance(), 0L, 20L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */