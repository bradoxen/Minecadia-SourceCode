package org.infusedpvp.features.types.phases.data;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;

public class Phase {
    private final String internalName;

    private final String displayName;

    private final Material material;

    private final List<String> lore;

    private final ChatColor color;

    private final LocalDateTime startTime;

    private final LocalDateTime endTime;

    public String getInternalName() {
        return this.internalName;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public Material getMaterial() {
        return this.material;
    }

    public List<String> getLore() {
        return this.lore;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public LocalDateTime getStartTime() {
        return this.startTime;
    }

    public LocalDateTime getEndTime() {
        return this.endTime;
    }

    public Phase(String internalName, String displayName, Material material, List<String> lore, ChatColor color, LocalDateTime startTime, LocalDateTime endTime) {
        this.internalName = internalName;
        this.displayName = displayName;
        this.material = material;
        this.lore = lore;
        this.color = color;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public boolean isActive(LocalDateTime now) {
        return (now.isAfter(this.startTime) && now.isBefore(this.endTime));
    }

    public String getFormattedTimeLeft(LocalDateTime now) {
        if (isActive(now)) {
            Duration duration = Duration.between(now, this.endTime);
            return formatDuration(duration);
        }
        return "N/A";
    }

    public String getFormattedTimeToStart(LocalDateTime now) {
        if (now.isBefore(this.startTime)) {
            Duration duration = Duration.between(now, this.startTime);
            return formatDuration(duration);
        }
        return "N/A";
    }

    public static String formatDuration(Duration duration) {
        long seconds = duration.getSeconds();
        long days = seconds / 86400L;
        seconds %= 86400L;
        long hours = seconds / 3600L;
        seconds %= 3600L;
        long minutes = seconds / 60L;
        seconds %= 60L;
        StringBuilder sb = new StringBuilder();
        if (days > 0L)
            sb.append(days).append(" day").append((days > 1L) ? "s " : " ");
        if (hours > 0L)
            sb.append(hours).append(" hour").append((hours > 1L) ? "s " : " ");
        if (minutes > 0L)
            sb.append(minutes).append(" minute").append((minutes > 1L) ? "s " : " ");
        if (seconds > 0L)
            sb.append(seconds).append(" second").append((seconds > 1L) ? "s" : "");
        return sb.toString().trim();
    }

    public boolean hasEnded(LocalDateTime now) {
        return now.isAfter(this.endTime);
    }

    public Duration getTimeLeft(LocalDateTime now) {
        if (hasEnded(now))
            return Duration.ZERO;
        if (isActive(now))
            return Duration.between(now, this.endTime);
        return Duration.between(this.startTime, this.endTime);
    }

    public Duration getTimeUntilStart(LocalDateTime now) {
        if (now.isBefore(this.startTime))
            return Duration.between(now, this.startTime);
        return Duration.ZERO;
    }
}


