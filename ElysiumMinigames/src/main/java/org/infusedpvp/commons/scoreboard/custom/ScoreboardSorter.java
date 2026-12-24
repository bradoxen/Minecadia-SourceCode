package org.infusedpvp.commons.scoreboard.custom;

import java.util.Comparator;

public class ScoreboardSorter implements Comparator<Board> {
   public int compare(Board o1, Board o2) {
      return o1.getPriority().getPriority() - o2.getPriority().getPriority();
   }
}
