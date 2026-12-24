package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.menu.EnchantPreviewMenu;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.struct.ReliveTask;

@CommandAlias("enchants|customenchants")
public class EnchantsCommand extends BaseCommand {
  private final EnchantPreviewMenu menu = new EnchantPreviewMenu();
  
  @Default
  public void onEnchants(Player player) {
    this.menu.openEnchants(player);
  }
  
  @Subcommand("relive")
  @CommandPermission("infused.admin")
  public void onTest(Player player) {
    new ReliveTask(player).runTaskTimer(Enchants.getInstance(), 0L, 2L);
  }
  
  @Subcommand("debug")
  @CommandPermission("infused.admin")
  public void onDebug(Player player) {
    EnchantDebug.ENABLED = !EnchantDebug.ENABLED;
    player.sendMessage(Enchants.prefix("You have {0} &7enchants debugging!", EnchantDebug.ENABLED ? "&a&lENABLED" : "&c&lDISABLED"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */