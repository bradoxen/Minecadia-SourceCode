package org.infusedpvp.factionextras.feature.ftop.struct;

import lombok.Getter;
import org.bukkit.entity.EntityType;

import java.util.List;
@Getter
public class ValuedLocation {
    private final long delay;

    private final long valuePerSpawner;

    private final EntityType entityType;

    private final List<TimedLong> spawnersInStack;

    public ValuedLocation(long valuePerSpawner, long delay, EntityType entityType, List<TimedLong> spawnersInStack) {
        this.valuePerSpawner = valuePerSpawner;
        this.delay = delay;
        this.entityType = entityType;
        this.spawnersInStack = spawnersInStack;
    }


    public int getAmount() {
        return this.spawnersInStack.size();
    }



    public void add(int toAdd) {
        for (int z = 1; z <= toAdd; z++)
            this.spawnersInStack.add(0, new TimedLong(System.currentTimeMillis(), this.valuePerSpawner, this.delay));
    }

    public long getTotalValue() {
        long toReturn = 0L;
        for (TimedLong timedLong : this.spawnersInStack)
            toReturn = (long) (toReturn + timedLong.getCurrentValue());
        return toReturn;
    }

    public long getCompletedValue() {
        return this.valuePerSpawner * this.spawnersInStack.size();
    }

    public boolean remove(int toRemove) {
        try {
            if (toRemove > 0)
                this.spawnersInStack.subList(0, toRemove).clear();
        } catch (IndexOutOfBoundsException e) {
            return true;
        }
        return this.spawnersInStack.isEmpty();
    }
}