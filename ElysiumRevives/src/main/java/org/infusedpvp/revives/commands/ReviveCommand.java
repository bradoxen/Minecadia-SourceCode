package org.infusedpvp.revives.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import java.beans.ConstructorProperties;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.revives.ReviveManager;
import org.infusedpvp.revives.RevivePlugin;
import org.infusedpvp.revives.menus.ReviveMenu;
import org.infusedpvp.revives.struct.PlayerDeath;

@CommandAlias("revive|rev")
@CommandPermission("group.srmod|infused.revive")
public class ReviveCommand extends BaseCommand {
   private ReviveManager reviveManager;

   @CommandCompletion("@players")
   @Syntax("<player> <reason>")
   @Default
   public void onRevive(Player player, OnlinePlayer onlinePlayer, @Default("No Reason Specified") String reason) {
      if (!player.hasPermission("infused.admin") && reason.equalsIgnoreCase("No Reason Specified")) {
         player.sendMessage(RevivePlugin.prefix("Specify a reason."));
         PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
      } else {
         List<PlayerDeath> deaths = (List)this.reviveManager.getPlayerDeaths().get(onlinePlayer.getPlayer().getUniqueId());
         if (deaths.isEmpty()) {
            player.sendMessage(RevivePlugin.prefix("This player had no deaths."));
            PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
         } else {
            (new ReviveMenu(onlinePlayer.getPlayer(), deaths, reason)).getInventory().open(player);
         }
      }
   }

   @ConstructorProperties({"reviveManager"})
   public ReviveCommand(ReviveManager reviveManager) {
      this.reviveManager = reviveManager;
   }
}
