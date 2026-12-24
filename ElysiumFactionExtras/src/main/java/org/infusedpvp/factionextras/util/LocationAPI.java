package org.infusedpvp.factionextras.util;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;

@Getter
@Setter
@NoArgsConstructor
public class LocationAPI {

    private World world;
    private double x;
    private double y;
    private double z;
    private EntityType entityType;
    private int amount;

    public LocationAPI(Location location, EntityType entityType, int amount) {
        this.world = location.getWorld();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.entityType = entityType;
        this.amount = amount;
    }

    public static LocationAPI deserialize(String str) {
        String[] parts = str.split(",");
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid location string: " + str);
        }
        World world = Bukkit.getWorld(parts[0]);
        if (world == null) {
            throw new IllegalArgumentException("Invalid world name in location string: " + str);
        }
        double x = Double.parseDouble(parts[1]);
        double y = Double.parseDouble(parts[2]);
        double z = Double.parseDouble(parts[3]);
        EntityType entityType = EntityType.valueOf(parts[4]);
        int amount = Integer.parseInt(parts[5]);
        Location location = new Location(world, x, y, z);
        return new LocationAPI(location, entityType, amount);
    }

    public String serialize() {
        return String.format("%s,%s,%s,%s,%s,%s", world.getName(), x, y, z, entityType.name(), amount);
    }
}