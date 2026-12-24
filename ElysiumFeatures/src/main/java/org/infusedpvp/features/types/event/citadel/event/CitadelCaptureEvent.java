package org.infusedpvp.features.types.event.citadel.event;

import com.massivecraft.factions.Faction;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.infusedpvp.commons.event.InfusedEvent;
import org.infusedpvp.features.types.event.citadel.data.Citadel;

public class CitadelCaptureEvent extends InfusedEvent {
    private final Citadel citadel;

    private final Faction faction;

    private final Player player;

    public Citadel getCitadel() {
        return this.citadel;
    }

    public Faction getFaction() {
        return this.faction;
    }

    public Player getPlayer() {
        return this.player;
    }

    public CitadelCaptureEvent(Citadel citadel, Faction faction, Player player) {
        this.citadel = citadel;
        this.faction = faction;
        this.player = player;
    }

    public HandlerList getHandlers() {
        return super.getHandlers();
    }
}


 