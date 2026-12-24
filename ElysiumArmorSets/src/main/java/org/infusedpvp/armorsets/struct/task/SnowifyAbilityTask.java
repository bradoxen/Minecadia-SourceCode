package org.infusedpvp.armorsets.struct.task;

import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.armorsets.ArmorSetPlugin;

public class SnowifyAbilityTask extends BukkitRunnable {
  private final Player player;
  
  private int waveCount;
  
  public SnowifyAbilityTask(Player player, int waveCount) {
    this.player = player;
    this.waveCount = waveCount;
  }
  
  public void run() {
    if (this.waveCount > 0) {
      this.waveCount--;
      for (int x = -1; x <= 2; x++) {
        for (int z = -1; z <= 2; z++) {
          Snowball snowball = this.player.launchProjectile(Snowball.class);
          snowball.setVelocity(new Vector(x * 0.25D, 1.0D, z * 0.25D));
          snowball.setMetadata("blizzardSnowballs", new FixedMetadataValue(ArmorSetPlugin.getInstance(), this.player.getName()));
        } 
      } 
    } else {
      cancel();
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */