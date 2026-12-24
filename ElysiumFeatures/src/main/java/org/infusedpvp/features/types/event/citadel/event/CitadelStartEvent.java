package org.infusedpvp.features.types.event.citadel.event;

import org.bukkit.event.HandlerList;
import org.infusedpvp.commons.event.InfusedEvent;
import org.infusedpvp.features.types.event.citadel.data.Citadel;

public class CitadelStartEvent extends InfusedEvent {
    private final Citadel citadel;

    public Citadel getCitadel() {
        return this.citadel;
    }

    public CitadelStartEvent(Citadel citadel) {
        this.citadel = citadel;
    }

    public HandlerList getHandlers() {
        return super.getHandlers();
    }

    public void call() {
        super.call();
    }
}


