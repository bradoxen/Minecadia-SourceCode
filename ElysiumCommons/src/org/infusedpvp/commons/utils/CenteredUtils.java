package org.infusedpvp.commons.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil.DefaultFontInfo;

public class CenteredUtils {
    private static final int CENTER_PX = 154;

    public CenteredUtils() {
    }

    public static void BroadcastCenteredMessage(String message) {
        message = StringUtil.color(message);
        int messagePxSize = 0;
        boolean previousCode = false;
        boolean isBold = false;
        char[] var4 = message.toCharArray();
        int toCompensate = var4.length;

        int spaceLength;
        for(spaceLength = 0; spaceLength < toCompensate; ++spaceLength) {
            char c = var4[spaceLength];
            if (c == 167) {
                previousCode = true;
            } else if (!previousCode) {
                StringUtil.DefaultFontInfo dFI = DefaultFontInfo.getDefaultFontInfo(c);
                messagePxSize += isBold ? dFI.getBoldLength() : dFI.getLength();
                ++messagePxSize;
            } else {
                previousCode = false;
                isBold = c == 'l' || c == 'L';
            }
        }

        int halvedMessageSize = messagePxSize / 2;
        toCompensate = 154 - halvedMessageSize;
        spaceLength = DefaultFontInfo.SPACE.getLength() + 1;
        StringBuilder sb = new StringBuilder();

        for(int compensated = 0; compensated < toCompensate; compensated += spaceLength) {
            sb.append(" ");
        }

        Bukkit.broadcastMessage(sb + message);
    }

    public static void sendCenteredMessage(Player player, String message) {
        if (message == null || message.equals("")) {
            player.sendMessage("");
        }

        message = StringUtil.color(message);
        int messagePxSize = 0;
        boolean previousCode = false;
        boolean isBold = false;
        char[] var5 = message.toCharArray();
        int toCompensate = var5.length;

        int spaceLength;
        for(spaceLength = 0; spaceLength < toCompensate; ++spaceLength) {
            char c = var5[spaceLength];
            if (c == 167) {
                previousCode = true;
            } else if (!previousCode) {
                StringUtil.DefaultFontInfo dFI = DefaultFontInfo.getDefaultFontInfo(c);
                messagePxSize += isBold ? dFI.getBoldLength() : dFI.getLength();
                ++messagePxSize;
            } else {
                previousCode = false;
                isBold = c == 'l' || c == 'L';
            }
        }

        int halvedMessageSize = messagePxSize / 2;
        toCompensate = 154 - halvedMessageSize;
        spaceLength = DefaultFontInfo.SPACE.getLength() + 1;
        StringBuilder sb = new StringBuilder();

        for(int compensated = 0; compensated < toCompensate; compensated += spaceLength) {
            sb.append(" ");
        }

        player.sendMessage(sb + message);
    }
}
