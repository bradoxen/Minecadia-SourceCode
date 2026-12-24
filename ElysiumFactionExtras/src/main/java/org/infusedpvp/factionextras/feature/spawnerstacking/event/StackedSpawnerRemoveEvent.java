package org.infusedpvp.factionextras.feature.spawnerstacking.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.infusedpvp.factionextras.feature.spawnerstacking.struct.StackedSpawner;
import org.infusedpvp.factionextras.feature.spawnerstacking.struct.StackedSpawner;

@Getter
@Setter
public class StackedSpawnerRemoveEvent extends Event implements Cancellable {
    private static HandlerList handlerList = new HandlerList();
    boolean cancelled = false;
    private StackedSpawner stackedSpawner;
    private int amountToRemove;
    private Player player;

    public StackedSpawnerRemoveEvent(StackedSpawner stackedSpawner, int amountToRemove, Player player) {
        this.stackedSpawner = stackedSpawner;
        this.amountToRemove = amountToRemove;
        this.player = player;
    }

    public HandlerList getHandlers() {
        return handlerList;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }
}