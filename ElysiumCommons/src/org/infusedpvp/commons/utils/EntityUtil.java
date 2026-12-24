package org.infusedpvp.commons.utils;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class EntityUtil {
    public EntityUtil() {
    }

    public static void pushAwayEntity(LivingEntity attacker, Entity entity, double speed) {
        Vector unitVector = entity.getLocation().toVector().subtract(attacker.getLocation().toVector()).normalize();
        entity.setVelocity(unitVector.multiply(speed));
    }
}
