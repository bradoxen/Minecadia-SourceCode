package org.infusedpvp.lootbags.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.menus.hype.HypeBox;
import org.infusedpvp.lootbags.menus.hype.HypeBoxView;

@CommandAlias("supersecrethypeviewcommand")
public class HypeViewCommand extends BaseCommand {
  private final LootBagPlugin plugin;
  
  public HypeViewCommand(LootBagPlugin plugin) {
    this.plugin = plugin;
  }
  
  @Default
  public void onDefault(Player player, String uuid) {
    UUID parsedUUID = UUID.fromString(uuid);
    HypeBox box = this.plugin.getHypeManager().getByUUID(parsedUUID);
    if (box != null) {
      HypeBoxView view = new HypeBoxView(box);
      view.getInventory().open(player);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */