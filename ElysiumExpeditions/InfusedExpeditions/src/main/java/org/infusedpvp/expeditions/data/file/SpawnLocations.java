package org.infusedpvp.expeditions.data.file;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;

public class SpawnLocations extends Configuration {
  public SpawnLocations() {
    super("spawns", ExpeditionPlugin.getInstance());
  }
  
  public void writeHubToConfig(Location location) {
    if (this.config.getConfigurationSection("location.hub") == null)
      this.config.createSection("location.hub"); 
    this.config.set("location.hub.x", location.getX());
    this.config.set("location.hub.y", location.getY());
    this.config.set("location.hub.z", location.getZ());
    this.config.set("location.hub.world", location.getWorld().getName());
    save();
  }
  
  public Location loadHubFromConfig() {
    if (this.config.getConfigurationSection("location.hub") == null)
      return null; 
    double x = this.config.getDouble("location.hub.x");
    double y = this.config.getDouble("location.hub.y");
    double z = this.config.getDouble("location.hub.z");
    String name = this.config.getString("location.hub.world");
    return new Location(Bukkit.getWorld(name), x, y, z);
  }
  
  public void writeSpawnToConfig(Location location, ExpeditionTier tier) {
    if (this.config.getConfigurationSection("location." + tier.name()) == null)
      this.config.createSection("location." + tier.name()); 
    this.config.set("location." + tier.name() + ".x", location.getX());
    this.config.set("location." + tier.name() + ".y", location.getY());
    this.config.set("location." + tier.name() + ".z", location.getZ());
    save();
  }
  
  public Location getForTier(ExpeditionTier tier) {
    if (this.config.getConfigurationSection("location." + tier.name()) == null)
      return null;

    double x = this.config.getDouble("location." + tier.name() + ".x");
    double y = this.config.getDouble("location." + tier.name() + ".y");
    double z = this.config.getDouble("location." + tier.name() + ".z");

    String name = "exp_uncharted_isles_1";
    return new Location(Bukkit.getWorld(name), x, y, z);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */