package org.infusedpvp.lootbags.struct;

import java.util.List;
import org.infusedpvp.lootmanager.struct.Reward;

public class EditorData {
  private final LootBag lootBag;
  
  private final List<Reward> rewardList;
  
  public EditorData(LootBag lootBag, List<Reward> rewardList) {
    this.lootBag = lootBag;
    this.rewardList = rewardList;
  }
  
  public LootBag getLootBag() {
    return this.lootBag;
  }
  
  public List<Reward> getRewardList() {
    return this.rewardList;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */