package org.infusedpvp.factionextras.feature.mobstacking.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@Setter
public class StackedEntityCreateEvent extends Event implements Cancellable {

    @Getter
    private static final HandlerList handlerList = new HandlerList();

    private final Location stackLocation;

    private final EntityType mergeType;

    private final int totalInStack;

    private boolean isCancelled;

    public StackedEntityCreateEvent(Location location, EntityType mergeType, int totalInStack) {
        this.stackLocation = location;
        this.mergeType = mergeType;
        this.totalInStack = totalInStack;
        this.isCancelled = false;
    }



    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }
}