package org.infusedpvp.expeditions.data.file;

import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.chest.ChestLocation;

public class ChestLocations extends Configuration {
  public ChestLocations() {
    super("locations", ExpeditionPlugin.getInstance());
  }
  
  public void writeChestToConfig(ChestLocation location) {
    if (this.config.getConfigurationSection("chests") == null)
      this.config.createSection("chests"); 
    this.config.createSection("chests." + location.getAssignedUUID());
    this.config.set("chests." + location.getAssignedUUID() + ".tier", location.getTier().name());
    this.config.set("chests." + location.getAssignedUUID() + ".x", location.getLocation().getBlockX());
    this.config.set("chests." + location.getAssignedUUID() + ".y", location.getLocation().getBlockY());
    this.config.set("chests." + location.getAssignedUUID() + ".z", location.getLocation().getBlockZ());
    this.config.set("chests." + location.getAssignedUUID() + ".world", location.getLocation().getWorld().getName());
    save();
  }
  
  public void remove(ChestLocation location) {
    if (this.config.getConfigurationSection("chests") == null)
      return; 
    this.config.set("chests." + location.getAssignedUUID(), null);
    location.setHologram(null);
    ExpeditionPlugin.getInstance().getExpeditionManager().getLocations().remove(location);
  }
  
  public void setup() {
    if (this.config.getConfigurationSection("chests") == null)
      return; 
    for (String s : this.config.getConfigurationSection("chests").getKeys(false)) {
      try {
        UUID uuid = UUID.fromString(s);
        ExpeditionTier tier = ExpeditionTier.fromName(this.config.getString("chests." + s + ".tier"));
        double x = this.config.getDouble("chests." + s + ".x");
        double y = this.config.getDouble("chests." + s + ".y");
        double z = this.config.getDouble("chests." + s + ".z");
        World world = Bukkit.getWorld(this.config.getString("chests." + s + ".world"));
        Location l = new Location(world, x, y, z);
        ChestLocation location = new ChestLocation(l, tier, uuid);
        if (l.getBlock().getType().equals(Material.CHEST))
          continue; 
        remove(location);
      } catch (Exception e) {
        e.printStackTrace();
      } 
    } 
    Bukkit.getLogger().info("Loaded " + ExpeditionPlugin.getInstance().getExpeditionManager().getLocations().size() + " Chest Locations!");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */