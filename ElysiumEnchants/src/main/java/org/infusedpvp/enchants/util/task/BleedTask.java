package org.infusedpvp.enchants.util.task;

import java.util.List;
import org.bukkit.Effect;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;

public class BleedTask extends BukkitRunnable {
  private final Player player;
  
  private int ticks;
  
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
    if (this.ticks-- <= 0 || this.player.isDead() || !this.player.isOnline() || !LocUtil.canPvp(this.player, this.player.getLocation())) {
      this.player.removeMetadata("bleedTask", Enchants.getInstance());
      cancel();
      return;
    } 
    if (!this.player.hasMetadata("bleed_healing")) {
      EntityUtil.damagePlayer(this.player, Math.random() * 2.0D + 1.0D);
      this.player.getWorld().playEffect(this.player.getLocation().clone().add(Math.random(), 0.5D, Math.random()), Effect.STEP_SOUND, 152);
    } else {
      this.player.setHealth(Math.min(this.player.getHealth() + 1.0D, this.player.getMaxHealth()));
      this.player.getWorld().playEffect(this.player.getLocation().clone().add(Math.random(), 0.5D, Math.random()), Effect.STEP_SOUND, 133);
    } 
    List<Player> nearbyPlayers = PlayerUtils.getNearbyPlayers(this.player.getLocation(), 7.0D, 7.0D, 7.0D);
    if (!nearbyPlayers.isEmpty())
      for (Player all : nearbyPlayers) {
        if (all == this.player)
          continue; 
        if (!all.hasMetadata("bloodLust"))
          continue; 
        if (all.hasMetadata("silence"))
          continue; 
        int level = all.getMetadata("bloodLust").get(0).asInt();
        double chance = 0.85D * level;
        if (!RandomUtil.getChance(chance))
          return; 
        double amountToHeal = RandomUtil.getRandDouble(1.0D, level);
        all.setHealth(Math.min(all.getHealth() + amountToHeal, all.getMaxHealth()));
        all.playSound(all.getLocation(), Sound.EAT, 0.4F, 0.6F);
      }  
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public int getTicks() {
    return this.ticks;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */