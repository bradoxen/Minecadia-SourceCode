package org.infusedpvp.features.types.arcade.event;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
public class ArcadeLeaveEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Player player;

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public ArcadeLeaveEvent(Player player) {
        this.player = player;
    }
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }
}


