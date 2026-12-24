package org.infusedpvp.expeditions.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.menu.ExpeditionMainMenu;

@CommandAlias("expeditions|expedition")
public class ExpeditionsCommand extends BaseCommand {
  private final ExpeditionPlugin plugin;
  
  public ExpeditionsCommand(ExpeditionPlugin plugin) {
    this.plugin = plugin;
  }
  
  @Default
  public void onDefault(Player player) {
    new ExpeditionMainMenu().show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */