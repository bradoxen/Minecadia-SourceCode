package org.infusedpvp.factionextras.feature.spawnerstacking.event;

import lombok.Getter;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
public class StackedSpawnerCreateEvent extends Event {
    private static final HandlerList handlerList = new HandlerList();

    private final Block block;

    private final EntityType entityType;

    private final Player player;

    public StackedSpawnerCreateEvent(Block block, EntityType entityType, Player player) {
        this.player = player;
        this.block = block;
        this.entityType = entityType;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }


    public HandlerList getHandlers() {
        return handlerList;
    }
}