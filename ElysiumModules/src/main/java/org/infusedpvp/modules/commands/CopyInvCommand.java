package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("copyinv")
@CommandPermission("infused.copyinv")
public class CopyInvCommand extends BaseCommand {
  @Default
  @CommandCompletion("@players")
  public void onCommand(Player player, OnlinePlayer target) {
    if (target == null) {
      player.sendMessage(ModulesPlugin.prefix("&cThat player is currently offline."));
      return;
    } 
    player.getInventory().setContents(target.getPlayer().getInventory().getContents());
    player.getInventory().setArmorContents(target.getPlayer().getInventory().getArmorContents());
    player.sendMessage(ModulesPlugin.prefix("You have copied &a{0}&7's inventory.", target.getPlayer().getName()));
  }
  
  @CommandCompletion("@players")
  @Subcommand("copy")
  public void onCopyOther(Player player, OnlinePlayer toCopy, OnlinePlayer target) {
    if (toCopy == null) {
      player.sendMessage(ModulesPlugin.prefix("&cThat player to copy is currently offline."));
      return;
    } 
    if (target == null) {
      player.sendMessage(ModulesPlugin.prefix("&cThat target is currently offline."));
      return;
    } 
    Player other = toCopy.getPlayer();
    Player targetPlayer = target.getPlayer();
    targetPlayer.getInventory().setContents(other.getInventory().getContents());
    targetPlayer.getInventory().setArmorContents(other.getInventory().getArmorContents());
    targetPlayer.sendMessage(ModulesPlugin.prefix("Your inventory has been replaced."));
    player.sendMessage(ModulesPlugin.prefix("You have set {0}'s inventory to &a{1}&7's inventory.", targetPlayer.getName(), other.getName()));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */