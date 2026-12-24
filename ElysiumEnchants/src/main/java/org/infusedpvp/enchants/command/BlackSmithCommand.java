package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.menu.ArmorSpecialMenu;

@CommandAlias("blacksmith|armorspecialist")
public class BlackSmithCommand extends BaseCommand {

  private final Enchants plugin;

  public BlackSmithCommand(Enchants plugin) {
    this.plugin = plugin;
  }


  @Default
  public void onCommand(Player player) {
    player.setMetadata("armorStuff", new FixedMetadataValue(plugin, true));
    new ArmorSpecialMenu().getInventory().open(player);
  }
}
