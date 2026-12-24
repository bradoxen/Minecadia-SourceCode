package org.infusedpvp.factionextras.feature.mobstacking.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDeathEvent;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedDrops;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedEntity;
@Getter
@Setter
public class StackedEntityDeathEvent extends Event {
    @Getter
    private static final HandlerList handlerList = new HandlerList();

    private final StackedEntity stackedEntity;
    private final EntityDeathEvent entityDeathEvent;
    private final StackedDrops stackedDrops;
    private int lootingLevel;
    private int amountKilled;

    public StackedEntityDeathEvent(StackedEntity stackedEntity, int lootingLevel, int amountKilled, StackedDrops stackedDrops, EntityDeathEvent entityDeathEvent) {
        this.stackedEntity = stackedEntity;
        this.lootingLevel = lootingLevel;
        this.amountKilled = amountKilled;
        this.stackedDrops = stackedDrops;
        this.entityDeathEvent = entityDeathEvent;
    }


    public HandlerList getHandlers() {
        return handlerList;
    }
}