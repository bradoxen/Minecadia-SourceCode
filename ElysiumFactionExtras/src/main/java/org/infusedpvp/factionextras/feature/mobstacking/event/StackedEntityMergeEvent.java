package org.infusedpvp.factionextras.feature.mobstacking.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedEntity;
@Getter
@Setter
public class StackedEntityMergeEvent extends Event implements Cancellable {

    @Getter
    private static final HandlerList handlerList = new HandlerList();

    private final StackedEntity stackedEntity;

    private final Location from;

    private final int amountAdded;

    private boolean isCancelled;

    public StackedEntityMergeEvent(StackedEntity stackedEntity, Location from, int amountAdded) {
        this.stackedEntity = stackedEntity;
        this.from = from;
        this.amountAdded = amountAdded;
    }



    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }
}