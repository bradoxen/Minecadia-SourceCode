package org.infusedpvp.features.types.event.stronghold.data;

import java.beans.ConstructorProperties;

import org.bukkit.ChatColor;

public enum StrongholdStatus {
    CONTROLLED("Controlled", ChatColor.GREEN),
    CONTROLLING("Controlling", ChatColor.AQUA),
    CONTESTED("Contested", ChatColor.RED),
    NEUTRALIZING("Neutralizing", ChatColor.YELLOW),
    NEUTRAL("Neutral", ChatColor.GREEN);

    private final String friendlyName;

    private final ChatColor color;

    public String getFriendlyName() {
        return this.friendlyName;
    }

    public ChatColor getColor() {
        return this.color;
    }

    @ConstructorProperties({"friendlyName", "color"})
    StrongholdStatus(String friendlyName, ChatColor color) {
        this.friendlyName = friendlyName;
        this.color = color;
    }

    public String getDisplayName() {
        return this.color + this.friendlyName;
    }
}


