package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("profile")
@CommandPermission("infused.admin")
public class ProfileCommand extends BaseCommand {
  @Default
  public void onCommand(OnlinePlayer target) {
    Player player = target.getPlayer();
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile == null) {
      player.sendMessage(ModulesPlugin.prefix("&cIt seems you're profile has not loaded."));
      return;
    } 
    player.sendMessage("");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */