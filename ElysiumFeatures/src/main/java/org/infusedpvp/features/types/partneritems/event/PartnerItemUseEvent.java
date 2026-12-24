package org.infusedpvp.features.types.partneritems.event;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class PartnerItemUseEvent extends Event implements Cancellable {
    private static final HandlerList handlerList = new HandlerList();

    private final Player player;

    private final PartnerItem partnerItem;

    private boolean isCancelled;

    public Player getPlayer() {
        return this.player;
    }

    public PartnerItem getPartnerItem() {
        return this.partnerItem;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }


    @ConstructorProperties({"player", "partnerItem"})
    public PartnerItemUseEvent(Player player, PartnerItem partnerItem) {
        this.player = player;
        this.partnerItem = partnerItem;
        this.isCancelled = false;
    }

    public HandlerList getHandlers() {
        return handlerList;
    }

    public boolean isCancelled() {
        return this.isCancelled;
    }

    public void setCancelled(boolean b) {
        this.isCancelled = b;
    }
}


