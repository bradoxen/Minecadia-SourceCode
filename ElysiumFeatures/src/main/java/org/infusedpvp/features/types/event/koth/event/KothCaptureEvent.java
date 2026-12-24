package org.infusedpvp.features.types.event.koth.event;

import com.massivecraft.factions.Faction;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.infusedpvp.commons.event.InfusedEvent;
import org.infusedpvp.features.types.event.koth.data.Koth;

public class KothCaptureEvent extends InfusedEvent {
    private final Koth koth;

    private final Faction faction;

    private final Player player;

    public Koth getKoth() {
        return this.koth;
    }

    public Faction getFaction() {
        return this.faction;
    }

    public Player getPlayer() {
        return this.player;
    }

    public KothCaptureEvent(Koth koth, Faction faction, Player player) {
        this.koth = koth;
        this.faction = faction;
        this.player = player;
    }

    public HandlerList getHandlers() {
        return super.getHandlers();
    }
}


