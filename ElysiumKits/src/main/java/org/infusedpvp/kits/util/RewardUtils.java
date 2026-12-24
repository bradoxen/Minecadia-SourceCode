package org.infusedpvp.kits.util;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.infusedpvp.kits.struct.KitReward;

public class RewardUtils {
  public static KitReward getRandomReward(List<KitReward> list) {
    double count = list.stream().mapToDouble(KitReward::getChance).sum();
    double rand = ThreadLocalRandom.current().nextDouble(0.0D, count);
    for (KitReward reward : list) {
      if ((rand -= reward.getChance()) <= 0.0D)
        return reward; 
    } 
    return list.get(list.size() - 1);
  }
  
  public static double getPercentageCount(List<KitReward> list) {
    return list.stream().mapToDouble(KitReward::getChance).sum();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */