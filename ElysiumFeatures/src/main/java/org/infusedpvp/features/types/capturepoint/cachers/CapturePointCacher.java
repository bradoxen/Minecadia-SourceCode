package org.infusedpvp.features.types.capturepoint.cachers;

import com.google.common.collect.Lists;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.capturepoint.enums.CapType;

public class CapturePointCacher {
    public static List<CapturePointCacher> getCachers() {
        return cachers;
    }

    private static final List<CapturePointCacher> cachers = Lists.newArrayList();

    private final String player;

    private final long whenPlayerCapped;

    private final CapType cap;

    private int time;

    private int xpEarned;

    private int moneyEarned;

    public int getMoneyEarned() {
        return this.moneyEarned;
    }

    public CapturePointCacher(Player player, CapType cap) {
        this.player = player.getName();
        this.whenPlayerCapped = System.currentTimeMillis();
        this.time = 0;
        this.xpEarned = 0;
        this.moneyEarned = 0;
        this.cap = cap;
        player.sendMessage(StringUtil.color("&a&lCapture Point &8➼ &7You have entered the cap zone!"));
        cachers.add(this);
    }

    public static CapturePointCacher getPlayer(Player player) {
        String name = player.getName();
        for (CapturePointCacher cacher : cachers) {
            if (!cacher.getPlayerName().equals(name))
                continue;
            return cacher;
        }
        return null;
    }

    public static CapturePointCacher getLongestPlayerAlive(CapType type) {
        if (cachers.isEmpty())
            return null;
        CapturePointCacher cacher = null;
        for (CapturePointCacher x : cachers) {
            if (x.getCapType() != type)
                continue;
            long time = x.getSecondsPlayerWasCapping();
            if (cacher != null && time <= cacher.getMilisecondsPlayerWasCapping())
                continue;
            cacher = x;
        }
        return cacher;
    }

    public static int getPlayersAround(CapType type) {
        int count = 0;
        for (CapturePointCacher cacher : cachers) {
            if (cacher.getCapType() != type)
                continue;
            count++;
        }
        return count;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(this.player);
    }

    public int getLMSTime() {
        return this.time;
    }

    public CapType getCapType() {
        return this.cap;
    }

    public boolean canCollectCash() {
        int min = 6;
        for (CapturePointCacher cacher : cachers) {
            if (cacher.getLMSTime() <= getLMSTime())
                continue;
            min--;
        }
        return (min >= 0);
    }

    public int getSecondsPlayerWasCapping() {
        return getMilisecondsPlayerWasCapping() / 1000;
    }

    public void addMoney(int amount) {
        this.moneyEarned += amount;
    }

    public void addExperience(int amount) {
        this.xpEarned += amount;
    }

    public int getExperienceEarned() {
        return this.xpEarned;
    }

    public void add() {
        this.time++;
    }

    public int getMilisecondsPlayerWasCapping() {
        return (int) (System.currentTimeMillis() - this.whenPlayerCapped);
    }

    public String getPlayerName() {
        return this.player;
    }

    public void remove() {
        cachers.remove(this);
    }

    public String formatTimeCapped(int seconds) {
        int minutes = seconds / 60;
        int hours = minutes / 60;
        seconds %= 60;
        StringBuilder builder = new StringBuilder();
        if (hours > 0)
            builder.append(hours).append("h, ");
        if (minutes > 0)
            builder.append(minutes).append("m, ");
        if (seconds > 0 || builder.toString().isEmpty())
            builder.append(seconds).append("s, ");
        return builder.substring(0, builder.toString().length() - 2);
    }
}


