package org.infusedpvp.features.types.event.koth.event;

import org.bukkit.event.HandlerList;
import org.infusedpvp.commons.event.InfusedEvent;
import org.infusedpvp.features.types.event.koth.data.Koth;

public class KothStartEvent extends InfusedEvent {
    private final Koth koth;

    public Koth getKoth() {
        return this.koth;
    }

    public KothStartEvent(Koth koth) {
        this.koth = koth;
    }

    public HandlerList getHandlers() {
        return super.getHandlers();
    }

    public void call() {
        super.call();
    }
}


