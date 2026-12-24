package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.lootmanager.utils.RetroUtils;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("grace")
public class GraceCommand extends BaseCommand {
  @Default
  public void onDefault(Player player) {
    if (ModulesPlugin.getInstance().getConfig().getBoolean("grace.toggled")) {
      player.sendMessage(StringUtil.color(""));
      player.sendMessage(StringUtil.color("&a&lGRACE MODE ACTIVE"));
      player.sendMessage(StringUtil.color(""));
      player.sendMessage(StringUtil.color("&7&nALL&7 TNT and Creepers are currently disabled."));
      player.sendMessage(StringUtil.color("&7This feature has been implemented to allow players to progress."));
      player.sendMessage(StringUtil.color(""));
      player.sendMessage(StringUtil.color("&cTNT &7and &aCreeper Eggs&7 will be allowed on &f08/11/23&7."));
      return;
    } 
    player.sendMessage(StringUtil.color(""));
    player.sendMessage(StringUtil.color("&c&lGRACE MODE DEACTIVATED"));
    player.sendMessage(StringUtil.color(""));
    player.sendMessage(StringUtil.color("&7ALL TNT and Creepers are currently enabled."));
    player.sendMessage(StringUtil.color(""));
    player.sendMessage(StringUtil.color("&aRaiding is now enabled during this period."));
  }
  
  @CommandPermission("infused.admin")
  @Subcommand("toggle")
  public void onToggle(Player player) {
    boolean currentState = ModulesPlugin.getInstance().getConfig().getBoolean("grace.toggled");
    player.sendMessage(ModulesPlugin.prefix("Grace is now {0}", RetroUtils.formatBoolean(!currentState)));
    ModulesPlugin.getInstance().getConfig().set("grace.toggled", !currentState);
    ModulesPlugin.getInstance().saveConfig();
    ModulesPlugin.getInstance().reloadConfig();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */