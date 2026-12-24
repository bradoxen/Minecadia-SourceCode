package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.menus.ModuleMenu;

@CommandAlias("modules")
@CommandPermission("infused.admin")
public class ModuleCommand extends BaseCommand {
  @Default
  public void onCommand(Player player) {
    player.sendMessage(ModulesPlugin.prefix("Saving all current modules..."));
    ModuleMenu.getInventory().open(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */