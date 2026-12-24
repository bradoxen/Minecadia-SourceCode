package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUtil;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("playtime")
public class PlaytimeCommand extends BaseCommand {
  @Default
  public void onDefault(Player player) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile == null) {
      player.sendMessage(ModulesPlugin.prefix("&cIt seems you're profile has not loaded."));
      return;
    } 
    long seconds = (System.currentTimeMillis() - profile.getPlayTime()) / 1000L;
    player.sendMessage(StringUtil.color("&5&lTotal Playtime"));
    player.sendMessage("");
    player.sendMessage(StringUtil.color(player.getDisplayName() + "&f's Play Time"));
    player.sendMessage(StringUtil.colorFormat("&5&l • &fYou have played a total of &d{0}&f on Galactic.", TimeUtil.formatSeconds(seconds)));
    player.sendMessage("");
    PlayerUtils.playSound(player, Sound.LAVA_POP, 0.75F);
  }
  
  public void onPlayTimeForOther(Player player, Player target) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(target.getUniqueId());
    if (profile == null) {
      player.sendMessage(ModulesPlugin.prefix("&cWe couldn't load {0} profile.", target.getName()));
      return;
    } 
    long seconds = (System.currentTimeMillis() - profile.getPlayTime()) / 1000L;
    player.sendMessage(StringUtil.color("&5&lTotal Playtime"));
    player.sendMessage("");
    player.sendMessage(StringUtil.color(player.getDisplayName() + "&f's Play Time"));
    player.sendMessage(StringUtil.colorFormat("&5&l • &f{0} has played a total of &d{0} on Galactic.", target.getName(), TimeUtil.formatSeconds(seconds)));
    player.sendMessage("");
    PlayerUtils.playSound(player, Sound.LAVA_POP, 0.75F);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */