package org.infusedpvp.features.utils;

import org.bukkit.ChatColor;
import org.bukkit.Color;

public class ColorUtils {
    public static Color toColor(ChatColor chatColor) {
        switch (chatColor) {
            case AQUA:
                return Color.AQUA;
            case BLACK:
                return Color.BLACK;
            case BLUE:
                return Color.BLUE;
            case DARK_AQUA:
                return Color.fromRGB(65535);
            case DARK_BLUE:
                return Color.fromRGB(170);
            case DARK_GRAY:
                return Color.fromRGB(5592405);
            case DARK_GREEN:
                return Color.fromRGB(43520);
            case DARK_PURPLE:
                return Color.fromRGB(11141290);
            case DARK_RED:
                return Color.fromRGB(11141120);
            case GOLD:
                return Color.fromRGB(16755200);
            case GRAY:
                return Color.GRAY;
            case GREEN:
                return Color.GREEN;
            case LIGHT_PURPLE:
                return Color.fromRGB(16733695);
            case RED:
                return Color.RED;
            case WHITE:
                return Color.WHITE;
            case YELLOW:
                return Color.YELLOW;
        }
        return Color.BLACK;
    }
}


