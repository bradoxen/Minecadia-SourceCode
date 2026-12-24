package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.types.PlayerCountModule;

@CommandAlias("playercount|unique")
@CommandPermission("infused.admin")
public class PlayerCountCommand extends BaseCommand {
  @Default
  public void onCommand(Player player) {
    int alts = PlayerUtils.getUniquePlayerCount();
    int onlinePlayers = Bukkit.getOnlinePlayers().size();
    float percent = (alts * 100) / onlinePlayers;
    String percentFormatted = String.format("%.2f", percent);
    player.sendMessage(StringUtil.color("&5&lInfused&d&lPvP &7(Player Count)"));
    player.sendMessage(StringUtil.color("&F&l • &fServer Count&7: &d" + onlinePlayers + " players &7(U: " + alts + ")"));
    player.sendMessage(StringUtil.color("&F&l • &fHighest Count&7: &d" + PlayerCountModule.getHighest() + " players"));
    player.sendMessage(StringUtil.color(""));
    player.sendMessage(StringUtil.color("&7The server consists of &f" + ((onlinePlayers == 1) ? "0" : percentFormatted) + "%&7 alts."));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */