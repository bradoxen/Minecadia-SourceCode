package org.infusedpvp.features.utils;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class Targeter {
    public static Player getTargetPlayer(Player player) {
        return getTarget(player, player.getWorld().getPlayers());
    }

    public static Entity getTargetEntity(Entity entity) {
        return getTarget(entity, entity.getWorld().getEntities());
    }

    public static <T extends Entity> T getTarget(Entity entity, Iterable<T> entities) {
        if (entity == null)
            return null;
        T target = null;
        double threshold = 1.0D;
        for (T other : entities) {
            Vector n = other.getLocation().toVector()
                    .subtract(entity.getLocation().toVector());
            if (entity.getLocation().getDirection().normalize().crossProduct(n)
                    .lengthSquared() < 1.0D &&
                    n.normalize().dot(
                            entity.getLocation().getDirection().normalize()) >= 0.0D)
                if (target == null ||
                        target.getLocation().distanceSquared(
                                entity.getLocation()) > other.getLocation()
                                .distanceSquared(entity.getLocation()))
                    target = other;
        }
        return target;
    }
}


 