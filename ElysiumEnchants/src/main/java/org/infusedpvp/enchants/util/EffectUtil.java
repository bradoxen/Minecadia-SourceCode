package org.infusedpvp.enchants.util;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;

public class EffectUtil {
  public static void applyEffect(Player player, PotionEffect effect) {
    boolean canOverride = canOverrideLevel(player, effect);
    if (canOverride) {
      if (player.hasPotionEffect(effect.getType()))
        player.getActivePotionEffects().stream()
          .filter(potionEffect -> (potionEffect.getType().getId() == effect.getType().getId()))
          .findFirst()
          .ifPresent(temp -> {
              PotionEffect pre = new PotionEffect(temp.getType(), temp.getDuration(), temp.getAmplifier(), temp.isAmbient());
              EffectRestoreTask task = new EffectRestoreTask(player, pre);
              RunnableBuilder.bind(task).runSyncLater((effect.getDuration() - 5));
            }); 
      player.addPotionEffect(effect, true);
    } 
  }
  
  public static boolean canOverrideLevel(Player player, PotionEffect effect) {
    if (player.hasPotionEffect(effect.getType())) {
      PotionEffect before = player.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType().getId() == effect.getType().getId())).findFirst().orElse(null);
      if (before == null)
        return true; 
      return (before.getAmplifier() < effect.getAmplifier() || (before.getAmplifier() == effect.getAmplifier() && before.getDuration() < effect.getDuration()));
    } 
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */