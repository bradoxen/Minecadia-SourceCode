package org.infusedpvp.rolls.utils;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

public class RollSpeedUtil {
   private static final int TICKET_TICK_DEDUCTION = 5;
   private static final int[] SPEEDS = new int[]{1, 3, 4, 5, 8, 12, 16};
   private static final Function<Integer, List<Integer>> SPEED_FUNCTION = (integer) -> {
      int[] speedRequirements = new int[]{0, 3, 5, 5, ThreadLocalRandom.current().nextInt(2, 6), ThreadLocalRandom.current().nextInt(3, 7), ThreadLocalRandom.current().nextInt(1, 3)};
      ArrayList<Integer> speedChanges = Lists.newArrayList();

      for(int i = speedRequirements.length - 1; i >= 0; --i) {
         if (speedRequirements[i] == 0) {
            speedChanges.add(0, 0);
         } else {
            for(int j = 0; j < speedRequirements[i]; ++j) {
               integer = integer - SPEEDS[i];
            }

            speedChanges.add(0, integer);
         }
      }

      return speedChanges;
   };
}
