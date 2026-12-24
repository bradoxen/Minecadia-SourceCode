package org.infusedpvp.enchants.util;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.listeners.FactionsBlockListener;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.BukkitUtil;
import com.sk89q.worldguard.bukkit.RegionContainer;
import com.sk89q.worldguard.bukkit.RegionQuery;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.association.RegionAssociable;
import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class LocUtil {
  public static String serializeLocation(Location location) {
    String world = (location.getWorld() != null) ? location.getWorld().getName() : "null";
    double x = location.getX();
    double y = location.getY();
    double z = location.getZ();
    float yaw = location.getYaw();
    float pitch = location.getPitch();
    return "@world;" + world + ":@x;" + x + ":@y;" + y + ":@z;" + z + ":@ya;" + yaw + ":@p;" + pitch;
  }
  
  public static Location deserializeLocation(String string) {
    Location location = new Location(Bukkit.getWorlds().get(0), 0.0D, 0.0D, 0.0D);
    String[] arr = string.split(":");
    int len = arr.length;
    for (String attribute : arr) {
      String[] split = attribute.split(";");
      if (split[0].equalsIgnoreCase("@world"))
        location.setWorld(Bukkit.getServer().getWorld(split[1])); 
      if (split[0].equalsIgnoreCase("@x"))
        location.setX(Double.parseDouble(split[1])); 
      if (split[0].equalsIgnoreCase("@y"))
        location.setY(Double.parseDouble(split[1])); 
      if (split[0].equalsIgnoreCase("@z"))
        location.setZ(Double.parseDouble(split[1])); 
      if (split[0].equalsIgnoreCase("@ya"))
        location.setYaw(Float.parseFloat(split[1])); 
      if (split[0].equalsIgnoreCase("@p"))
        location.setPitch(Float.parseFloat(split[1])); 
    } 
    return location;
  }
  
  public static Collection<Player> getNearbyPlayers(Player player, double radius, boolean filterVanish, boolean filterStaff) {
    List<Player> players = new ArrayList<>();
    for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
      if (!(entity instanceof Player))
        continue; 
      Player other = (Player)entity;
      if (other == player || (filterVanish && !player.canSee(other)))
        continue; 
      if (filterStaff && other.hasPermission("group.staff"))
        continue; 
      players.add(other);
    } 
    return players;
  }
  
  public static String getWorldName(World world) {
    String worldName = world.getName().toLowerCase();
    if (worldName.equals("world"))
      return "&aOverworld"; 
    if (worldName.contains("nether"))
      return "&cNether"; 
    if (worldName.contains("end"))
      return "&eEnd"; 
    if (worldName.contains("desert"))
      return "&eDesert"; 
    if (worldName.contains("road"))
      return "&bRoad"; 
    return "&aOverworld";
  }
  
  public static boolean canBreakWorldGuard(Player player, Location location) {
    WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
    LocalPlayer localPlayer = worldGuard.wrapPlayer(player);
    RegionContainer container = worldGuard.getRegionContainer();
    RegionQuery query = container.createQuery();
    return query.testState(location, localPlayer, DefaultFlag.BUILD);
  }
  
  public static boolean canBreak(Player player, Location location) {
    if (!canBreakWorldGuard(player, location))
      return false; 
    return FactionsBlockListener.playerCanBuildDestroyBlock(player, location, "build", true);
  }
  
  public static boolean isOutsideOfBorder(Player player, Location location) {
    if (player == null || player.getWorld() == null)
      return true; 
    WorldBorder worldBorder = player.getWorld().getWorldBorder();
    double size = worldBorder.getSize() / 2.0D;
    Location center = worldBorder.getCenter();
    double x = location.getX() - center.getX(), z = location.getZ() - center.getZ();
    return (x >= size || -x > size || z >= size || -z > size);
  }
  
  public static boolean isWilderness(Location location) {
    return Board.getInstance().getFactionAt(new FLocation(location)).isWilderness();
  }
  
  public static boolean canPvp(Player player, Location loc) {
    WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
    LocalPlayer localPlayer = worldGuard.wrapPlayer(player);
    RegionContainer container = worldGuard.getRegionContainer();
    RegionQuery query = container.createQuery();
    return (query.queryState(loc, localPlayer, DefaultFlag.PVP) != StateFlag.State.DENY);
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
  
  public static boolean isSameBlockLocation(Location one, Location two) {
    if (one.getWorld() == null || two.getWorld() == null)
      return false; 
    return (one.getWorld().getName().equalsIgnoreCase(two.getWorld().getName()) && 
      one.getBlockX() == two.getBlockX() && 
      one.getBlockY() == two.getBlockY() && 
      one.getBlockZ() == two.getBlockZ());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */