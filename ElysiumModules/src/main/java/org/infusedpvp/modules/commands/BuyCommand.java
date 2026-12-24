package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;

@CommandAlias("buy|store|purchase")
public class BuyCommand extends BaseCommand {
  @Default
  public void onDefault(Player player) {
    player.sendMessage("");
    player.sendMessage(StringUtil.color("&5&lServer &d&lStore &8[&7Click Link&8]"));
    player.sendMessage(StringUtil.color("&d&l • &f&nstore.elysiumnetwork.com"));
    player.sendMessage("");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */