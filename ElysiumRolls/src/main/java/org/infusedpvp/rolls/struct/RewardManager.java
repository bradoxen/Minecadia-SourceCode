package org.infusedpvp.rolls.struct;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.struct.SubLootTable;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.rolls.RollPlugin;

public class RewardManager {
   private final RollPlugin plugin;

   public RewardManager(RollPlugin plugin) {
      this.plugin = plugin;
   }

   public List<Reward> getRewardPool(RollType type) {
      return this.plugin.getLootManager().findLootTable(type.getInternalName() + "_SLOT").getActiveTable().getRewards();
   }

   public List<Reward> getRewardItems(RollType type, int amount) {
      SubLootTable table = this.plugin.getLootManager().findLootTable(type.getInternalName() + "_SLOT").getActiveTable();
      if (table.getRewards().isEmpty()) {
         return Lists.newArrayList();
      } else {
         ArrayList<Reward> rewardItems = Lists.newArrayList();

         for(int i = 0; i < amount; ++i) {
            rewardItems.add(RewardUtils.getRandomReward(table.getRewards()));
         }

         return rewardItems;
      }
   }
}
