package org.infusedpvp.factionextras.feature.printer.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@Setter
public class PlayerPrinterExitEvent extends PlayerEvent implements Cancellable {

    @Getter
    private static final HandlerList handlers = new HandlerList();

    private final ExitReason exitReason;

    private boolean cancelled;

    public PlayerPrinterExitEvent(Player who, ExitReason exitReason) {
        super(who);
        this.exitReason = exitReason;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public enum ExitReason {
        ENEMY_NEAR, ILLEGAL_ACTION, COMMAND, DEFAULT
    }
}