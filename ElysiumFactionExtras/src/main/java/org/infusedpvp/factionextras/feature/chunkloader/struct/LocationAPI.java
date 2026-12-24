package org.infusedpvp.factionextras.feature.chunkloader.struct;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;


@Getter
@Setter
@NoArgsConstructor
public class LocationAPI {

    private World world;
    private double x;
    private double y;
    private double z;
    private long lastTime;

    public LocationAPI(Location location, long lastTime) {
        this.world = location.getWorld();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.lastTime = lastTime;
    }

    public static LocationAPI deserialize(String str) {
        String[] parts = str.split(":");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid location string: " + str);
        }
        World world = Bukkit.getWorld(parts[0]);
        if (world == null) {
            throw new IllegalArgumentException("Invalid world name in location string: " + str);
        }
        double x = Double.parseDouble(parts[1]);
        double y = Double.parseDouble(parts[2]);
        double z = Double.parseDouble(parts[3]);
        long time = Long.parseLong(parts[4]);
        Location location = new Location(world, x, y, z);
        return new LocationAPI(location, time);
    }

    public String serialize() {
        return String.format("%s:%s:%s:%s:%s", world.getName(), x, y, z, lastTime);
    }
}
