package org.infusedpvp.factionextras.feature.printer.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@Setter
public class PlayerPrinterChargeEvent extends PlayerEvent implements Cancellable {

    @Getter
    private static final HandlerList HANDLERS = new HandlerList();

    private double amountCharged;
    private boolean cancelled = false;

    public PlayerPrinterChargeEvent(Player player, double amountCharged) {
        super(player);
        this.amountCharged = amountCharged;
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }
}