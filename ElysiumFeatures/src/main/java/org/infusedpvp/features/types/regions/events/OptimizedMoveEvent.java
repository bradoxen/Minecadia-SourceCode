package org.infusedpvp.features.types.regions.events;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import java.util.Set;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerMoveEvent;

public class OptimizedMoveEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final Player player;

    private final PlayerMoveEvent moveEvent;

    private final Set<ProtectedRegion> currentRegions;

    private final Location from;

    private final Location to;

    private boolean isCancelled;

    public Player getPlayer() {
        return this.player;
    }

    public PlayerMoveEvent getMoveEvent() {
        return this.moveEvent;
    }

    public Set<ProtectedRegion> getCurrentRegions() {
        return this.currentRegions;
    }

    public Location getFrom() {
        return this.from;
    }

    public Location getTo() {
        return this.to;
    }

    public OptimizedMoveEvent(Player player, PlayerMoveEvent moveEvent, Set<ProtectedRegion> currentRegions, Location from, Location to) {
        this.player = player;
        this.moveEvent = moveEvent;
        this.currentRegions = currentRegions;
        this.from = from;
        this.to = to;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public boolean hasCurrentRegions() {
        return !this.currentRegions.isEmpty();
    }

    public boolean isWithinRegion(String regionID) {
        if (this.currentRegions.isEmpty())
            return false;
        return this.currentRegions.stream().anyMatch(region -> region.getId().equals(regionID));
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


