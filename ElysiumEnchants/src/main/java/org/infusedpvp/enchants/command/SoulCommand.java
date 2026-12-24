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
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.struct.Rarity;

@CommandAlias("soul|givesoul")
@CommandPermission("enforced.admin")
public class SoulCommand extends BaseCommand {
  @HelpCommand
  public void onHelp(CommandSender sender) {
    sender.sendMessage(Enchants.prefix("&cUsage: /givesoul <gem|tracker> <player> (amount=1|rarity)"));
  }
  
  @Subcommand("gem")
  @CommandCompletion("@players @nothing")
  public void onGem(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
    Player target = targetPlayer.getPlayer();
    PlayerUtils.giveOrDropProtectedItem(target, SoulGem.getSoulGem(amount), -1);
    target.updateInventory();
    target.sendMessage(Enchants.prefix("You've received a &6&lSoul Gem&7 with {0}{1} soul{2}&7.", SoulGem.getColor(amount), amount, (amount == 1) ? "" : "s"));
    sender.sendMessage(Enchants.prefix("You gave {0} a &6&lSoul Gem&7 with {1}{2} soul{3}&7.", target.getName(), SoulGem.getColor(amount), amount, (amount == 1) ? "" : "s"));
  }
  
  @Subcommand("tracker")
  @CommandCompletion("@players @rarities")
  public void onTracker(CommandSender sender, OnlinePlayer targetPlayer, Rarity rarity) {}
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */