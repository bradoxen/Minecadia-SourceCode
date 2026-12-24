package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.enchants.menu.EnchantsMenu;

@CommandAlias("ench|enchanter|ce")
public class EnchanterCommand extends BaseCommand {
  @Default
  public void onEnchanter(Player player) {
    EnchantsMenu.getInventory().open(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */