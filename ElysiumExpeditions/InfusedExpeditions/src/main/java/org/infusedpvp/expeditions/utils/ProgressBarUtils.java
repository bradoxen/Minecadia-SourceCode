package org.infusedpvp.expeditions.utils;

import com.google.common.base.Strings;
import org.bukkit.ChatColor;

public class ProgressBarUtils {
  public static String getProgressBar(int current, int max, int totalBars, char symbol, ChatColor completedColor, ChatColor notCompletedColor) {
    float percent = (float) current / max;
    int progressBars = (int)(totalBars * percent);

    return Strings.repeat("" + completedColor + symbol, progressBars) + Strings.repeat("" + notCompletedColor + symbol, totalBars - progressBars);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */