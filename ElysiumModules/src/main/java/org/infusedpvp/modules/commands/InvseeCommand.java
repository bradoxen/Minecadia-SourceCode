package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.menus.InvseeMenu;

@CommandPermission("essentials.invsee")
@CommandAlias("invsee|viewinv|inventory")
public class InvseeCommand extends BaseCommand {
  @CommandCompletion("@players")
  @Default
  public void onCommand(Player player, OnlinePlayer onlinePlayer) {
    if (onlinePlayer == null) {
      player.sendMessage(StringUtil.color("&b&lInvsee &8➼ &cThis player is currently offline or invalid."));
      return;
    } 
    if (player.hasPermission("infused.admin")) {
      player.sendMessage(StringUtil.color("&b&lInvsee &8➼ &aBypassing any immunity!"));
      InvseeMenu invseeMenu = new InvseeMenu(onlinePlayer.getPlayer());
      invseeMenu.getInventory().open(player);
      return;
    } 
    if (onlinePlayer.getPlayer().hasPermission("infused.admin") || onlinePlayer.getPlayer().hasMetadata("encryptedMask")) {
      player.sendMessage(StringUtil.color("&b&lInvsee &8➼ &cThis player is currently immune to /invsee!"));
      return;
    } 
    InvseeMenu menu = new InvseeMenu(onlinePlayer.getPlayer());
    menu.getInventory().open(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */