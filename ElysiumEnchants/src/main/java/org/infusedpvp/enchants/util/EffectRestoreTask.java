package org.infusedpvp.enchants.util;

import java.beans.ConstructorProperties;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

public class EffectRestoreTask implements Runnable {
  private final Player player;
  
  private final PotionEffect before;
  
  @ConstructorProperties({"player", "before"})
  public EffectRestoreTask(Player player, PotionEffect before) {
    this.player = player;
    this.before = before;
  }
  
  public void run() {
    if (!this.player.isOnline())
      return; 
    if (this.player.hasPotionEffect(this.before.getType())) {
      PotionEffect effect = this.player.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType() == this.before.getType())).findFirst().orElse(null);
      if (effect == null || this.before.getAmplifier() > effect.getAmplifier())
        return; 
      if (effect.getAmplifier() == this.before.getAmplifier()) {
        if (this.before.getDuration() > effect.getDuration())
          this.player.addPotionEffect(this.before, true); 
      } else {
        this.player.addPotionEffect(this.before, true);
      } 
    } else {
      this.player.addPotionEffect(this.before);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */