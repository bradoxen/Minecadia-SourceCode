package org.infusedpvp.features.events;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.infusedpvp.features.Feature;

@Getter
public class FeatureDisableEvent extends Event {
    public static HandlerList handlers = new HandlerList();
    private final Feature feature;

    public FeatureDisableEvent(Feature feature) {
        this.feature = feature;
    }
    public static HandlerList getHandlerList() {
        return handlers;
    }
    public HandlerList getHandlers() {
        return handlers;
    }

    public void call() {
        Bukkit.getServer().getPluginManager().callEvent(this);
    }
}


