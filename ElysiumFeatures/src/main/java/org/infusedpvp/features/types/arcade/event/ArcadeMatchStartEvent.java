package org.infusedpvp.features.types.arcade.event;

import lombok.Getter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;

@Getter
public class ArcadeMatchStartEvent extends Event {

    @Getter
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final MatchInfo matchInfo;

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public ArcadeMatchStartEvent(MatchInfo info) {
        this.matchInfo = info;
    }
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }
}


