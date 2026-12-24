package org.infusedpvp.lootbags.manager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.menus.hype.HypeBox;
import org.infusedpvp.lootbags.tasks.HypeChatTask;

public class HypeManager {
  private final List<HypeBox> activeHypeBoxes = new ArrayList<>();
  
  public List<HypeBox> getActiveHypeBoxes() {
    return this.activeHypeBoxes;
  }
  
  private final Set<UUID> openingHypeBoxes = new HashSet<>();
  
  private HypeChatTask hypeChatTask;
  
  public Set<UUID> getOpeningHypeBoxes() {
    return this.openingHypeBoxes;
  }
  
  public void setHypeChatTask(HypeChatTask hypeChatTask) {
    this.hypeChatTask = hypeChatTask;
  }
  
  public HypeChatTask getHypeChatTask() {
    return this.hypeChatTask;
  }
  
  public void createHypeChat() {
    if (this.hypeChatTask != null)
      return; 
    this.hypeChatTask = new HypeChatTask(this);
    this.hypeChatTask.runTaskTimerAsynchronously(LootBagPlugin.getInstance(), 0L, 20L);
  }
  
  public void removePlayer(Player player) {
    this.openingHypeBoxes.remove(player.getUniqueId());
  }
  
  public void addPlayer(Player player) {
    this.openingHypeBoxes.add(player.getUniqueId());
  }
  
  public HypeBox getByUUID(UUID uuid) {
    return this.activeHypeBoxes.stream().filter(hypeBox -> hypeBox.getOpener().getUniqueId().equals(uuid)).findFirst().orElse(null);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */