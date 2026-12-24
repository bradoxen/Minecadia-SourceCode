package org.infusedpvp.modules.modules.types;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "DONATOR")
public class DonatorModule extends Module implements Listener {
  public void onStart() {
    runTask(Bukkit.getScheduler().runTaskTimerAsynchronously(ModulesPlugin.getInstance(), () -> {
            StringBuilder builder = new StringBuilder();

            for (Player player : Bukkit.getOnlinePlayers()) {
              if (!player.hasPermission("group.elysiumplus") || player.isOp() || player.hasPermission("*"))
                continue;

              builder.append((builder.length() == 0) ? "" : ", ").append(player.getDisplayName());
            }

            Bukkit.broadcastMessage("");
            Bukkit.broadcastMessage(StringUtil.color("&8&l&m---------------------------------"));
            Bukkit.broadcastMessage(StringUtil.color("&fOnline &4&lElysium&f+ &fRanks"));
            Bukkit.broadcastMessage(StringUtil.color((builder.length() == 0) ? "&7&oNone..." : builder.toString()));
            Bukkit.broadcastMessage("");
            Bukkit.broadcastMessage(StringUtil.color("&fPurchase this rank at &cstore.elysiumnetwork.xyz&f!"));
            Bukkit.broadcastMessage(StringUtil.color("&8&l&m---------------------------------"));
          }, 10800L, 36000L));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
  public void onExpChange(PlayerExpChangeEvent event) {
    Player player = event.getPlayer();
    double multi = 0.0D;

    if(player.hasPermission("group.elysiumplus"))
        multi = 3.5D;
    if (player.hasPermission("group.elysium"))
        multi = 3.0D;
    if (player.hasPermission("group.galactic"))
        multi = 2.5D;
    if (player.hasPermission("group.velocity"))
        multi = 1.5D;

    if (multi > 0.0D)
      event.setAmount((int)(event.getAmount() * multi)); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */