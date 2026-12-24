package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.enchants.menu.BlenderMenu;

@CommandAlias("blender|tinkerer|enchantblender")
@CommandPermission("command.blender")
public class BlenderCommand extends BaseCommand {
  @Default
  public void onCommand(Player player) {
    new BlenderMenu(player).open();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */