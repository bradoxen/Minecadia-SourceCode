package org.infusedpvp.features.types.deadmanchest.boss;

import com.google.common.base.Strings;
import org.bukkit.ChatColor;

public class ProgressBarUtils {
    public static String getProgressBar(int current, int max, int totalBars, char symbol, ChatColor completedColor, ChatColor notCompletedColor) {
        float percent = current / max;
        int progressBars = (int) (totalBars * percent);
        return Strings.repeat("" + completedColor + symbol, progressBars) + Strings.repeat("" + notCompletedColor + symbol, totalBars - progressBars);
    }
}


