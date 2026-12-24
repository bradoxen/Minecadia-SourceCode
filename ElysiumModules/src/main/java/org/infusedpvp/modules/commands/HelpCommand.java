package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.menus.HelpMenu;

@CommandAlias("faq|help|ehelp|features")
public class HelpCommand extends BaseCommand {
  @Default
  public void onDefault(Player player) {
    new HelpMenu().getInventory().open(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */