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
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.orbs.ArmorOrb;
import org.infusedpvp.enchants.item.orbs.WeaponOrb;

@CommandAlias("orb|giveorb")
@CommandPermission("enforced.admin")
public class OrbCommand extends BaseCommand {
  @HelpCommand
  public void onHelp(CommandSender sender) {
    sender.sendMessage(Enchants.prefix("&cUsage: /{0} <armor|weapon> <player> (amount=1)"));
  }
  
  @Default
  @CommandCompletion("armor|weapon @players")
  public void onOrb(CommandSender sender, String orbType, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
    ItemStack orb;
    orbType = orbType.toLowerCase();
    if (!orbType.equals("armor") && !orbType.equals("weapon")) {
      onHelp(sender);
      return;
    } 
    if (orbType.equals("weapon")) {
      orb = WeaponOrb.get().getItem().clone();
    } else {
      orb = ArmorOrb.get().getItem().clone();
    } 
    orb.setAmount(amount);
    Player target = targetPlayer.getPlayer();
    PlayerUtils.giveOrDropProtectedItem(target, orb, -1);
    target.updateInventory();
    target.sendMessage(Enchants.prefix("You've received {0}x {1} Orb{2}.", amount, orbType.equals("armor") ? "Armor" : "Weapon", (amount == 1) ? "" : "s"));
    sender.sendMessage(Enchants.prefix("You gave {0} {1}x {2} Orb{3}.", target.getName(), amount, orbType.equals("armor") ? "Armor" : "Weapon", (amount == 1) ? "" : "s"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */