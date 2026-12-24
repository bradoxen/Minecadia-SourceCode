package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("loot|eloot|loottrust")
public class LootCommand extends BaseCommand {
  private String prefix(String string, Object... arguments) {
    return StringUtil.color("&5&lLoot &8➼ &7") + StringUtil.colorFormat(string, arguments);
  }
  
  @co.aikar.commands.annotation.HelpCommand
  public void onHelp(Player player) {
    player.sendMessage(StringUtil.color("&5&LLoot Commands &f(Priority Pickup)"));
    player.sendMessage(StringUtil.color("&5• &b/loot trust <player> &7- allows players to pickup your kill loot."));
    player.sendMessage(StringUtil.color("&5• &b/loot untrust <player> &7- removes players from your trusted kill loot."));
    player.sendMessage(StringUtil.color("&5• &b/loot list &7- view your current trusted players."));
  }
  
  @Subcommand("list")
  public void onList(Player player) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile == null) {
      player.sendMessage(prefix("&cIt seems like there is a problem with your profile, talk to a admin to fix this."));
      return;
    } 
    if (profile.getTrustedLoot().isEmpty()) {
      player.sendMessage(prefix("&cYou currently have 0 players in your trusted loot."));
      return;
    } 
    player.sendMessage(prefix("&aYou currently have {0} players in your trusted loot.", profile.getTrustedLoot()));
    for (String all : profile.getTrustedLoot())
      player.sendMessage(StringUtil.color("&5• &b" + all)); 
  }
  
  @Subcommand("trust")
  @CommandCompletion("@players @null")
  public void onTrust(Player player, OnlinePlayer onlinePlayer) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile == null) {
      player.sendMessage(prefix("&cIt seems like there is a problem with your profile, talk to a admin to fix this."));
      return;
    } 
    if (profile.getTrustedLoot().contains(onlinePlayer.getPlayer().getName())) {
      player.sendMessage(prefix("&cThis player has already been added to your trusted loot."));
      return;
    } 
    player.sendMessage(prefix("&a{0} will now have access to pickup your loot.", onlinePlayer.getPlayer().getName()));
    profile.getTrustedLoot().add(onlinePlayer.getPlayer().getName().toUpperCase());
  }
  
  @Subcommand("untrust")
  public void onRemove(Player player, String name) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile == null) {
      player.sendMessage(prefix("&cIt seems like there is a problem with your profile, talk to a admin to fix this."));
      return;
    } 
    String formatted = name.toUpperCase();
    if (!profile.getTrustedLoot().contains(formatted)) {
      player.sendMessage(prefix("&c'{0}' is not in your trusted loot.", name));
      return;
    } 
    player.sendMessage(prefix("&a{0} will no longer have access to pickup your loot.", name));
    profile.getTrustedLoot().remove(formatted);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */