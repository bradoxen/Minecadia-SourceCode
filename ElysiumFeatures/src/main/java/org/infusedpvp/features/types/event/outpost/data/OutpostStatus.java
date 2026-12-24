package org.infusedpvp.features.types.event.outpost.data;

import org.bukkit.ChatColor;

public enum OutpostStatus {
    CONTROLLED("Controlled", ChatColor.GREEN),
    CONTROLLING("Controlling", ChatColor.AQUA),
    CONTESTED("Contested", ChatColor.RED),
    NEUTRALIZING("Neutralizing", ChatColor.YELLOW),
    NEUTRAL("Neutral", ChatColor.GREEN);

    OutpostStatus(String friendlyName, ChatColor color) {
        this.friendlyName = friendlyName;
        this.color = color;
    }

    private final String friendlyName;

    private final ChatColor color;

    public String getFriendlyName() {
        return this.friendlyName;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public String getDisplayName() {
        return this.color + this.friendlyName;
    }
}


