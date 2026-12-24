package org.infusedpvp.lootbags.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.infusedpvp.lootbags.struct.EditorData;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.lootmanager.struct.Reward;

public class EditorManager {
  private final Map<UUID, EditorData> rewards = new HashMap<>();
  
  public void addReward(Player player, LootBag lootBag, Reward reward) {
    EditorData editorData = this.rewards.getOrDefault(player.getUniqueId(), new EditorData(lootBag, new ArrayList()));
    editorData.getRewardList().add(reward);
    this.rewards.put(player.getUniqueId(), editorData);
  }
  
  public void removeReward(Player player, Reward reward) {
    if (!this.rewards.containsKey(player.getUniqueId()))
      return; 
    EditorData editorData = this.rewards.get(player.getUniqueId());
    editorData.getRewardList().remove(reward);
    this.rewards.put(player.getUniqueId(), editorData);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */