package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("dmgcap|cap")
@CommandPermission("infused.admin")
public class SetCapCommand extends BaseCommand {
  @co.aikar.commands.annotation.HelpCommand
  public void onHelp(Player player) {
    double cap = ModulesPlugin.getInstance().getConfig().getDouble("dmg-cap");
    player.sendMessage(ModulesPlugin.prefix("Current DMG Cap: &f" + cap));
  }
  
  @Subcommand("set")
  public void onCap(Player player, double cap) {
    ModulesPlugin.getInstance().getConfig().set("dmg-cap", cap);
    ModulesPlugin.getInstance().saveConfig();
    ModulesPlugin.getInstance().reloadConfig();
    player.sendMessage(ModulesPlugin.prefix("New DMG Cap: &f" + cap));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */