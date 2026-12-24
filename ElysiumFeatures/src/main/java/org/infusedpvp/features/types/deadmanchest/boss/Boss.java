package org.infusedpvp.features.types.deadmanchest.boss;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public interface Boss {
    String getDisplayName();

    LivingEntity getBukkitEntity();

    boolean isDead();

    void setDead(boolean paramBoolean);

    void respawn(Location paramLocation);

    long getLastAttackTime();

    void setLastAttackTime(long paramLong);

    void redoHoloLines();

    void remove();
}


