package org.infusedpvp.factionextras.feature.mobstacking.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedEntity;
@Getter
@Setter
public class StackedEntityPostCreateEvent extends Event implements Cancellable {

    @Getter
    private static final HandlerList handlerList = new HandlerList();

    private final StackedEntity stackedEntity;

    private boolean isCancelled;

    public StackedEntityPostCreateEvent(StackedEntity stackedEntity) {
        this.stackedEntity = stackedEntity;
        this.isCancelled = false;
    }

    public HandlerList getHandlers() {
        return handlerList;
    }

}