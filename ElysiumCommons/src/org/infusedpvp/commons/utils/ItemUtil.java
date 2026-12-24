package org.infusedpvp.commons.utils;

import org.bukkit.ChatColor;

public class ItemUtil {
    public ItemUtil() {
    }

    public static String getXPBar(int xp, int maxXp, int count) {
        return getXPBar(xp, maxXp, count, ChatColor.RED, ChatColor.GREEN);
    }

    public static String getXPBar(int xp, int maxXp, int count, ChatColor notCompletedColor, ChatColor completedColor) {
        return getXPBar(xp, maxXp, count, ChatColor.RED, ChatColor.GREEN, ':');
    }

    public static String getXPBar(int xp, int maxXp, int count, ChatColor notCompletedColor, ChatColor completedColor, char symbol) {
        float percent = (float)xp / (float)maxXp;
        int progressBars = (int)((float)count * percent);
        int leftOver = count - progressBars;
        StringBuilder sb = new StringBuilder();
        sb.append(completedColor);

        int i;
        for(i = 0; i < progressBars; ++i) {
            sb.append(symbol);
        }

        sb.append(notCompletedColor);

        for(i = 0; i < leftOver; ++i) {
            sb.append(symbol);
        }

        return sb.toString();
    }
}
