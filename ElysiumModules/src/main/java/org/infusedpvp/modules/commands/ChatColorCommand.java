package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.menus.ChatColorMenu;

@CommandAlias("chatcolor|color")
public class ChatColorCommand extends BaseCommand {
  @Default
  public void onCommand(Player player) {
    ChatColorMenu.getInventory().open(player);
  }
  
  @Default
  @CommandPermission("infused.admin")
  public void onGive(Player player, ChatColor color) {
    player.getInventory().addItem(ChatColorMenu.getRedeemableVoucher(color));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */