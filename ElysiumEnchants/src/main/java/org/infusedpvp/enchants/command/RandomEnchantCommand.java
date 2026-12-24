package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.struct.Rarity;

@CommandAlias("randomenchant")
@CommandPermission("command.randomenchant")
public class RandomEnchantCommand extends BaseCommand {
  @Default
  @CommandCompletion("@players @rarities true|false")
  public void onCommand(CommandSender sender, OnlinePlayer player, Rarity rarity, @Default("false") Boolean max) {
    PlayerUtils.giveOrDropProtectedItem(player.getPlayer(), EnchantBook.get().getRandomEnchantBook(rarity, max), -1);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */