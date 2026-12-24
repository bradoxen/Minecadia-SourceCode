package org.infusedpvp.modules.utils;

import java.util.concurrent.CompletableFuture;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.modules.ModulesPlugin;

public class TeleportUtils {
  public static void queueTeleport(Player player, Location location) {
    if (ModulesPlugin.getInstance().getCombatManager().isInCombat(player)) {
      player.sendMessage(ModulesPlugin.prefix("&cYou were unable to teleport since you are currently in combat."));
      return;
    } 
    FeaturesPlugin.getInstance().getEssentials().getUser(player).getAsyncTeleport().teleport(location, null, PlayerTeleportEvent.TeleportCause.COMMAND, new CompletableFuture());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */