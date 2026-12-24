package org.infusedpvp.commons.utils;

import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.BukkitUtil;
import com.sk89q.worldguard.bukkit.RegionContainer;
import com.sk89q.worldguard.bukkit.RegionQuery;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.StateFlag.State;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class LocationUtil {
    public LocationUtil() {
    }

    public static List<Player> getNearbyPlayers(Entity entity) {
        return getNearbyPlayers(entity.getLocation());
    }

    public static List<Player> getNearbyPlayers(Entity entity, double distance) {
        return getNearbyPlayers(entity.getLocation(), distance);
    }

    public static List<Player> getNearbyPlayers(Location location) {
        return getNearbyPlayers(location, 25.0);
    }

    public static List<Player> getNearbyPlayers(Location location, double distance) {
        double distanceSquared = distance * distance;
        return (List)Bukkit.getOnlinePlayers().stream().filter((player) -> {
            return player.getWorld().getUID().equals(location.getWorld().getUID());
        }).filter((player) -> {
            return player.getLocation().distanceSquared(location) < distanceSquared;
        }).collect(Collectors.toList());
    }

    public static List<Entity> getNearbyEntities(Location location, double distance) {
        return new ArrayList(location.getWorld().getNearbyEntities(location, distance, distance, distance));
    }

    public static List<Entity> getNearbyEntities(Entity entity, double distance) {
        return getNearbyEntities(entity.getLocation(), distance);
    }

    public static List<Entity> getNearbyEntities(Location location, EntityType entityType, double distance) {
        return (List)getNearbyEntities(location, distance).stream().filter((entity) -> {
            return entity.getType() == entityType;
        }).collect(Collectors.toList());
    }

    public static List<Entity> getNearbyEntities(Entity entity, EntityType entityType, double distance) {
        return getNearbyEntities(entity.getLocation(), entityType, distance);
    }

    public static List<Entity> getNearbyEntities(Location location, EntityType entityType, double x, double y, double z) {
        return (List)location.getWorld().getNearbyEntities(location, x, y, z).stream().filter((entity) -> {
            return entity.getType() == entityType;
        }).collect(Collectors.toList());
    }

    public static List<Entity> getNearbyEntities(Entity entity, EntityType entityType, double x, double y, double z) {
        return getNearbyEntities(entity.getLocation(), entityType, x, y, z);
    }

    public static Location setY(Location location, int y) {
        location.setY(location.getY() + (double)y);
        return location;
    }

    public static Location setZ(Location location, int z) {
        location.setZ(location.getZ() + (double)z);
        return location;
    }

    public static Location setX(Location location, int x) {
        location.setX(location.getX() + (double)x);
        return location;
    }

    public static String toStringLocation(Location location) {
        double x = location.getX();
        double y = location.getY();
        double z = location.getZ();
        float yaw = location.getYaw();
        float pitch = location.getPitch();
        String world = location.getWorld().getName();
        return world + " " + x + " " + y + " " + z + " " + yaw + " " + pitch;
    }

    public static Location fromStringLocation(String location) {
        String[] list = location.split(" ");
        World world = Bukkit.getWorld(list[0]);
        double x = Double.parseDouble(list[1]);
        double y = Double.parseDouble(list[2]);
        double z = Double.parseDouble(list[3]);
        float yaw = Float.parseFloat(list[4]);
        float pitch = Float.parseFloat(list[5]);
        Location l = new Location(world, x, y, z);
        l.setPitch(pitch);
        l.setYaw(yaw);
        return l;
    }

    public static Location findHighestBlock(Location location) {
        if (location.getBlock().getType() == Material.AIR) {
            while(location.getBlock().getType() == Material.AIR && location.getY() > 0.0) {
                location.add(0.0, -1.0, 0.0);
            }

            return location;
        } else {
            if (location.getBlock().getType() != Material.AIR) {
                while(location.getBlock().getType() != Material.AIR && location.getY() < 256.0) {
                    location.add(0.0, 1.0, 0.0);
                }

                location.add(0.0, -1.0, 0.0);
            }

            return location;
        }
    }

    public static boolean isSameBlockLocation(Location one, Location two) {
        if (one.getWorld() != null && two.getWorld() != null) {
            return one.getWorld().getName().equalsIgnoreCase(two.getWorld().getName()) && one.getBlockX() == two.getBlockX() && one.getBlockY() == two.getBlockY() && one.getBlockZ() == two.getBlockZ();
        } else {
            return false;
        }
    }

    public static Collection<Player> getNearbyPlayers(Player player, double radius, boolean filterVanish, boolean filterStaff) {
        List<Player> players = new ArrayList();
        Iterator var6 = player.getNearbyEntities(radius, radius, radius).iterator();

        while(true) {
            Player other;
            do {
                do {
                    do {
                        Entity entity;
                        do {
                            if (!var6.hasNext()) {
                                return players;
                            }

                            entity = (Entity)var6.next();
                        } while(!(entity instanceof Player));

                        other = (Player)entity;
                    } while(other == player);
                } while(filterVanish && !player.canSee(other));
            } while(filterStaff && other.hasPermission("group.staff"));

            players.add(other);
        }
    }

    public static String getWorldName(World world) {
        String worldName = world.getName().toLowerCase();
        if (worldName.equals("world")) {
            return "&aOverworld";
        } else if (worldName.contains("nether")) {
            return "&cNether";
        } else if (worldName.contains("end")) {
            return "&eEnd";
        } else if (worldName.contains("desert")) {
            return "&eDesert";
        } else {
            return worldName.contains("road") ? "&bRoad" : "&aOverworld";
        }
    }

    public static boolean canBreakWorldGuard(Player player, Location location) {
        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        LocalPlayer localPlayer = worldGuard.wrapPlayer(player);
        RegionContainer container = worldGuard.getRegionContainer();
        RegionQuery query = container.createQuery();
        return query.testState(location, localPlayer, new StateFlag[]{DefaultFlag.BUILD});
    }

    public static boolean isOutsideOfBorder(Player player, Location location) {
        if (player != null && player.getWorld() != null) {
            WorldBorder worldBorder = player.getWorld().getWorldBorder();
            double size = worldBorder.getSize() / 2.0;
            Location center = worldBorder.getCenter();
            double x = location.getX() - center.getX();
            double z = location.getZ() - center.getZ();
            return x >= size || -x > size || z >= size || -z > size;
        } else {
            return true;
        }
    }

    public static boolean canPvp(Player player, Location loc) {
        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        LocalPlayer localPlayer = worldGuard.wrapPlayer(player);
        RegionContainer container = worldGuard.getRegionContainer();
        RegionQuery query = container.createQuery();
        return query.queryState(loc, localPlayer, new StateFlag[]{DefaultFlag.PVP}) != State.DENY;
    }

    public static Set<ProtectedRegion> getRegions(Location location) {
        RegionManager regionManager = WorldGuardPlugin.inst().getRegionManager(location.getWorld());
        ApplicableRegionSet regionSet = regionManager.getApplicableRegions(location);
        return regionSet.getRegions();
    }

    public static List<String> getRegionIds(Location location) {
        RegionManager regionManager = WorldGuardPlugin.inst().getRegionManager(location.getWorld());
        return regionManager.getApplicableRegionsIDs(BukkitUtil.toVector(location));
    }
}
