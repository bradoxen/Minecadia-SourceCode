package org.infusedpvp.features.types.regions.events;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class LeaveRegionEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final Player player;

    private final ProtectedRegion region;

    private final String regionID;

    private boolean isCancelled;

    public Player getPlayer() {
        return this.player;
    }

    public ProtectedRegion getRegion() {
        return this.region;
    }

    public String getRegionID() {
        return this.regionID;
    }

    public LeaveRegionEvent(Player player, ProtectedRegion region, String regionID) {
        this.player = player;
        this.region = region;
        this.regionID = regionID;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public boolean isCancelled() {
        return this.isCancelled;
    }

    public void setCancelled(boolean b) {
        this.isCancelled = b;
    }
}


 