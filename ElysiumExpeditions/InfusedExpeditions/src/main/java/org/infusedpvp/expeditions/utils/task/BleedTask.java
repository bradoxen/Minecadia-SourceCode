package org.infusedpvp.expeditions.utils.task;

import org.bukkit.Effect;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.util.EntityUtil;

public class BleedTask extends BukkitRunnable {
  private final Player player;
  
  private int ticks;
  
  public org.infusedpvp.expeditions.utils.task.Player getPlayer() {
    return this.player;
  }
  
  public void setTicks(int ticks) {
    this.ticks = ticks;
  }
  
  public int getTicks() {
    return this.ticks;
  }
  
  public BleedTask(Player player, int ticks) {
    this.player = player;
    this.ticks = ticks;
    if (player.hasMetadata("bleedTask")) {
      this.ticks = -1;
    } else {
      player.setMetadata("bleedTask", new FixedMetadataValue(Enchants.getInstance(), this));
    } 
  }
  
  public void run() {
    if (this.ticks-- <= 0 || this.player.isDead() || !this.player.isOnline()) {
      this.player.removeMetadata("bleedTask", Enchants.getInstance());
      cancel();
      return;
    } 
    EntityUtil.damagePlayer(this.player, Math.random() * 2.0D + 1.0D);
    this.player.getWorld().playEffect(this.player.getLocation().clone().add(Math.random(), 0.5D, Math.random()), Effect.STEP_SOUND, 152);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */