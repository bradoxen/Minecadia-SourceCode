package org.infusedpvp.lootbags.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.lootbags.LootBagPlugin;

public class LootBagSaleTask extends BukkitRunnable {
  public void run() {
    for (Player all : Bukkit.getOnlinePlayers()) {
      all.sendMessage("");
      all.sendMessage(StringUtil.center("&7Unlock the " + ((LootBagPlugin.getInstance().getManager().findShowcasedLootBag() == null) ? "&7Not Found" : (LootBagPlugin.getInstance().getManager().findShowcasedLootBag().getDisplayName() + "&r &7here!"))));
      all.sendMessage(StringUtil.center("&b&nstore.elysiumnetwork.com"));
      all.sendMessage("");
    } 
  }
}

