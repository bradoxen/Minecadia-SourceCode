package org.infusedpvp.factionextras.feature.printer.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@Setter
public class PlayerPrinterEnterEvent extends PlayerEvent implements Cancellable {

    @Getter
    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    public PlayerPrinterEnterEvent(Player who) {
        super(who);
    }

    public HandlerList getHandlers() {
        return handlers;
    }

}