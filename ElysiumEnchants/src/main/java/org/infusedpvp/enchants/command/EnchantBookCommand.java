package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.item.crystals.SlotCrystal;

@CommandAlias("enchantbook|giveenchant")
@CommandPermission("enforced.admin")
public class EnchantBookCommand extends BaseCommand {
  @HelpCommand
  public void onHelp(CommandSender sender) {
    sender.sendMessage(Enchants.prefix("&cUsage: /giveenchant <enchant|crystal> <player> (amount=1|enchant) (level=max) (successChance=100) (destroyChance=0) (expedition=false)"));
  }
  
  @Subcommand("enchant")
  @CommandCompletion("@players @enchants")
  public void onEnchant(OnlinePlayer targetPlayer, InfusedEnchant enchant, @Optional Integer enchantLevel, @Default("100") Integer successChance, @Default("0") Integer destroyChance, @Default("false") Boolean expedtion) {
    int level = enchant.getInfo().maxLevel();
    if (enchantLevel != null && enchantLevel > 0)
      level = enchantLevel; 
    Player target = targetPlayer.getPlayer();
    PlayerUtils.giveOrDropProtectedItem(target, EnchantBook.get().getEnchantBook(enchant, level, successChance, destroyChance, expedtion), -1);
  }
  
  @Subcommand("crystal")
  @CommandCompletion("@players @nothing")
  public void onCrystal(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer toGive) {
    int amount = 1;
    if (toGive != null && toGive > 0)
      amount = toGive; 
    Player target = targetPlayer.getPlayer();
    ItemStack crystal = SlotCrystal.get().getItem().clone();
    crystal.setAmount(amount);
    PlayerUtils.giveOrDropProtectedItem(target, crystal, -1);
    target.updateInventory();
    target.sendMessage(Enchants.prefix("You've received {0}x Slot Crystal{1}.", amount, (amount == 1) ? "" : "s"));
    sender.sendMessage(Enchants.prefix("You gave {0} {1}x Slot Crystal{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */