package org.infusedpvp.armorsets.tasks;

import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;

public class ParticleTask extends BukkitRunnable {
  private final NotificationFeature feature = FeatureManager.getInstance().getByClass(NotificationFeature.class);
  
  public void run() {
    for (UUID uuid : ArmorSetPlugin.getInstance().getArmorSetRegistry().getActivePlayerSet().keySet()) {
      Player player = Bukkit.getPlayer(uuid);
      if (player == null || !player.isOnline())
        continue; 
      if (ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player) instanceof org.infusedpvp.armorsets.sets.types.PirateSet) {
        if (player.hasMetadata("vanish") || player.hasMetadata("invis"))
          continue; 
        if (!LocUtil.canPvp(player, player.getLocation()))
          continue; 
        ParticleEffect.LAVA.sendToPlayers(Bukkit.getOnlinePlayers().stream().filter(other -> !this.feature.isDisabledFor(other, NotificationType.SET_PARTICLES)).collect(Collectors.toList()), player.getLocation(), (float)Math.random(), (float)Math.random(), (float)Math.random(), 0.5F, 20);
      } 
      if (!(ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player) instanceof org.infusedpvp.armorsets.sets.types.RoverSet) || 
        player.hasMetadata("vanish") || player.hasMetadata("invis"))
        continue; 
      if (!LocUtil.canPvp(player, player.getLocation()))
        continue; 
      ParticleEffect.CLOUD.sendToPlayers(Bukkit.getOnlinePlayers().stream().filter(other -> !this.feature.isDisabledFor(other, NotificationType.SET_PARTICLES)).collect(Collectors.toList()), player.getLocation(), (float)Math.random(), (float)Math.random(), (float)Math.random(), 0.3F, 17);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */