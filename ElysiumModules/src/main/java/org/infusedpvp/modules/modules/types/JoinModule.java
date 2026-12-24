package org.infusedpvp.modules.modules.types;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.github.paperspigot.Title;
import org.infusedpvp.commons.utils.CenteredUtils;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "JOIN")
public class JoinModule extends Module implements Listener {
  @EventHandler
  public void onPlayerJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (!player.hasPlayedBefore()) {
      LootBag lootBag = LootBagPlugin.getInstance().getManager().getByName("STARTER");
      if (lootBag != null) {
        Logger.log("Giving " + player.getName() + " a starter bundle (First Join)");
        player.getInventory().addItem(lootBag.getLootBag());
      } 
    } 
    Bukkit.getScheduler().runTaskLaterAsynchronously(ModulesPlugin.getInstance(), () -> {
          for (int i = 0; i < 50; i++)
            player.sendMessage(""); 
          CenteredUtils.sendCenteredMessage(player, "&7Welcome, &5&l" + player.getName() + "&7 to &5&lElysium&d&lNetwork");
          CenteredUtils.sendCenteredMessage(player, "&nCompete&7 to become the richest faction!");
          player.sendMessage("");
          CenteredUtils.sendCenteredMessage(player, "&D&lDISCORD: &fdiscord.gg/elysiumnetwork");
          CenteredUtils.sendCenteredMessage(player, "&D&lSTORE: &fstore.elysiumnetwork.xyz");
          player.sendMessage("");
          CenteredUtils.sendCenteredMessage(player, "&6&lRECOMMENDED VERSION: &f&n1.8.8&r &7(Lunar Client)");
          player.sendMessage("");
          player.playSound(player.getLocation(), Sound.ENDERDRAGON_WINGS, 1.0F, 1.55F);
        }, 5L);
    player.sendTitle(new Title(StringUtil.color("&5&lGalactic &d&lRealm"), StringUtil.color("&7You are currently connected to &fFactions&7."), 10, 40, 10));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */