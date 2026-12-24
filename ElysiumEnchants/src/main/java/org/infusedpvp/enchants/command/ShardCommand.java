package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.shard.DepthStriderShard;

@CommandAlias("shard|giveshard")
@CommandPermission("enforced.admin")
public class ShardCommand extends BaseCommand {
  @HelpCommand
  @Subcommand("help")
  public void onHelp(CommandSender sender) {
    sender.sendMessage(Enchants.prefix("&cUsage: /giveshard <depth> <player> (amount=1)"));
  }
  
  @Subcommand("depth")
  @CommandCompletion("@players @nothing")
  public void onShard(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
    Player target = targetPlayer.getPlayer();
    ItemStack shard = DepthStriderShard.get().getItem().clone();
    shard.setAmount(amount);
    PlayerUtils.giveOrDropProtectedItem(target, shard, -1);
    target.updateInventory();
    target.sendMessage(Enchants.prefix("You've received {0}x Depth Strider Shard{1}.", amount, (amount == 1) ? "" : "s"));
    sender.sendMessage(Enchants.prefix("You gave {0} {1}x Depth Strider Shard{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */