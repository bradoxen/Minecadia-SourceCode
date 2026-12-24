package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.pouch.EnchantPouch;
import org.infusedpvp.enchants.struct.Rarity;

@CommandAlias("givepouch|enchantpouch")
@CommandPermission("enforced.admin")
public class EnchantPouchCommand extends BaseCommand {
  @HelpCommand
  public void onHelp(CommandSender sender) {
    sender.sendMessage(Enchants.prefix("Usage: /givepouch <rarity> <player> (amount=1)"));
  }
  
  @Default
  @CommandCompletion("@rarities @players @nothing")
  public void onEnchantPouch(CommandSender sender, String rarityName, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
    Player target = targetPlayer.getPlayer();
    for (int i = 0; i < amount; i++)
      PlayerUtils.giveOrDropProtectedItem(target, EnchantPouch.getEnchantPouch(rarityName.equalsIgnoreCase("halloween") ? null : Rarity.getByName(rarityName)), -1); 
    target.updateInventory();
    String rarityDisplay = rarityName.equalsIgnoreCase("halloween") ? "&6Halloween" : Rarity.getByName(rarityName).getDisplayName();
    target.sendMessage(Enchants.prefix(StringUtil.format("You've received {0}x {2} &7Enchant Pouch{1}.", amount, (amount == 1) ? "" : "es", rarityDisplay)));
    sender.sendMessage(Enchants.prefix(StringUtil.format("You gave {0} {1}x {3} &7Enchant Pouch{2}.", target.getName(), amount, (amount == 1) ? "" : "es", rarityDisplay)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */