package org.infusedpvp.commons.event;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class InfusedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    public InfusedEvent() {
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public void call() {
        Bukkit.getServer().getPluginManager().callEvent(this);
    }
}
