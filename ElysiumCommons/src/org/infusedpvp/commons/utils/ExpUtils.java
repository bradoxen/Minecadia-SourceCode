package org.infusedpvp.commons.utils;

import org.bukkit.entity.Player;

public class ExpUtils {
    public ExpUtils() {
    }

    public static void giveExperience(Player player, int amount, boolean message) {
        player.giveExp(amount);
        if (message) {
            player.sendMessage(StringUtil.color("&a&l+ " + amount + " EXP"));
        }

    }

    public static void removeExperience(Player player, int amount, boolean message) {
        int xp = player.getTotalExperience();
        player.setTotalExperience(0);
        player.setLevel(0);
        player.setExp(0.0F);
        player.giveExp(xp - amount);
        if (message) {
            player.sendMessage(StringUtil.color("&c&l- " + amount + " EXP"));
        }

    }

    public static boolean hasExperience(Player player, int amount) {
        return player.getTotalExperience() >= amount;
    }

    public static int getExperience(Player player) {
        return player.getTotalExperience();
    }
}
