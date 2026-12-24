package org.infusedpvp.features.utils;

import com.massivecraft.factions.FLocation;
import org.bukkit.Location;

public final class FLocationUtil {
    public static FLocation fromString(String str) {
        str = str.replace("[", "").replace("]", "");
        String[] parts = str.split(",");
        if (parts.length != 3)
            throw new IllegalArgumentException("Invalid FLocation string format: " + str);
        String worldName = parts[0];
        int x = Integer.parseInt(parts[1]);
        int z = Integer.parseInt(parts[2]);
        return FLocation.wrap(worldName, x, z);
    }

    public static FLocation fromLocation(Location location) {
        return FLocation.wrap(location);
    }

    public static String toString(FLocation fLocation) {
        return fLocation.toString();
    }
}


