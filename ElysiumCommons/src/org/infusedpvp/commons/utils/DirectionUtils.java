package org.infusedpvp.commons.utils;

import org.bukkit.entity.Player;

public enum DirectionUtils {
    NORTH(0),
    SOUTH(180),
    EAST(90),
    WEST(270);

    private final int degrees;

    private DirectionUtils(int degrees) {
        this.degrees = degrees;
    }

    public static DirectionUtils getDirection(Player player) {
        float yaw = player.getLocation().getYaw();
        if (yaw < 0.0F) {
            yaw += 360.0F;
        }

        if (!(yaw >= 315.0F) && !(yaw < 45.0F)) {
            if (yaw < 135.0F) {
                return WEST;
            } else if (yaw < 225.0F) {
                return NORTH;
            } else {
                return yaw < 315.0F ? EAST : null;
            }
        } else {
            return SOUTH;
        }
    }

    public int getDegrees() {
        return this.degrees;
    }
}
