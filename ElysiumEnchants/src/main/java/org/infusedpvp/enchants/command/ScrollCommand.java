package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.misc.HolyWater;
import org.infusedpvp.enchants.item.scroll.BlackScroll;
import org.infusedpvp.enchants.item.scroll.CleanseScroll;
import org.infusedpvp.enchants.item.scroll.FounderScroll;
import org.infusedpvp.enchants.item.scroll.HolyWhiteScroll;
import org.infusedpvp.enchants.item.scroll.RenameScroll;
import org.infusedpvp.enchants.item.scroll.StarExtractorScroll;
import org.infusedpvp.enchants.item.scroll.StatTrackerScroll;
import org.infusedpvp.enchants.item.scroll.TransmogScroll;
import org.infusedpvp.enchants.item.scroll.WhiteScroll;

@CommandAlias("scroll|givescroll")
@CommandPermission("enforced.admin")
public class ScrollCommand extends BaseCommand {
  @HelpCommand
  public void onHelp(CommandSender sender) {
    sender.sendMessage(Enchants.prefix("&cUsage: /givescroll <white|black|rename|founder|cleanse|transmog|holywhite|holywater|stattracker> <player> (amount=1) (heroic=false)"));
  }
  
  @Default
  @CommandCompletion("white|black|rename|transmog|holywhite|founder|cleanse|holywater|starextractor|stattracker @players @nothing true|false")
  public void onScroll(CommandSender sender, String[] args) {
    ItemStack itemStack1;
    int i;
    String name;
    ItemStack scroll, holyWater, statTracker;
    if (args.length < 2) {
      onHelp(sender);
      return;
    } 
    String argument = args[0].toLowerCase();
    Player target = getTarget(sender, args[1]);
    if (target == null)
      return; 
    int amount = 1;
    if (args.length > 2 && StringUtil.isInt(args[2]) && (amount = Integer.parseInt(args[2])) < 0)
      amount = 1; 
    boolean heroic = (args.length > 3 && args[3].equals("true"));
    String s = argument;
    switch (s) {
      case "transmog":
        itemStack1 = TransmogScroll.get().getItem();
        itemStack1.setAmount(amount);
        PlayerUtils.giveOrDropProtectedItem(target, itemStack1, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Transmog Scroll{1}.", amount, (amount == 1) ? "" : "s"));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Transmog Scroll{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
        break;
      case "starextractor":
        itemStack1 = StarExtractorScroll.createItem();
        itemStack1.setAmount(amount);
        PlayerUtils.giveOrDropProtectedItem(target, itemStack1, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Star Extractor Scroll{1}.", amount, (amount == 1) ? "" : "s"));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Star Extractor Scroll{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
        break;
      case "cleanse":
        itemStack1 = CleanseScroll.get().getItem();
        itemStack1.setAmount(amount);
        PlayerUtils.giveOrDropProtectedItem(target, itemStack1, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Cleanse Scroll{1}.", amount, (amount == 1) ? "" : "s"));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Cleanse Scroll{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
        break;
      case "founder":
        itemStack1 = FounderScroll.get().getItem();
        itemStack1.setAmount(amount);
        PlayerUtils.giveOrDropProtectedItem(target, itemStack1, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Founder Scroll{1}.", amount, (amount == 1) ? "" : "s"));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Founder Scroll{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
        break;
      case "black":
      case "white":
        for (i = 0; i < amount; i++) {
          ItemStack itemStack;
          if (argument.equals("black")) {
            itemStack = BlackScroll.get().getBlackScroll(heroic);
          } else {
            itemStack = WhiteScroll.get().getItem();
          } 
          PlayerUtils.giveOrDropProtectedItem(target, itemStack, -1);
        } 
        target.updateInventory();
        name = argument.equals("black") ? ((heroic ? "Heroic " : "") + "Black") : "White";
        target.sendMessage(Enchants.prefix("You've received {0}x {2} Scroll{1}.", amount, (amount == 1) ? "" : "s", name));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x {3} Scroll{2}.", target.getName(), amount, (amount == 1) ? "" : "s", name));
        break;
      case "rename":
        scroll = RenameScroll.getRenameScroll();
        scroll.setAmount(amount);
        PlayerUtils.giveOrDropProtectedItem(target, scroll, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Rename Scroll{1}.", amount, (amount == 1) ? "" : "s"));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Rename Scroll{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
        break;
      case "holywhite":
        scroll = HolyWhiteScroll.get().getItem();
        scroll.setAmount(amount);
        PlayerUtils.giveOrDropProtectedItem(target, scroll, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Holy White Scroll{1}.", amount, (amount == 1) ? "" : "s"));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Holy White Scroll{2}.", target.getName(), amount, (amount == 1) ? "" : "s"));
        break;
      case "holywater":
        holyWater = HolyWater.get().getItem();
        if (amount != 1)
          holyWater = HolyWater.get().getItem(amount); 
        PlayerUtils.giveOrDropProtectedItem(target, holyWater, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Holy Water.", 1));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Holy Water.", target.getName(), amount));
        break;
      case "stattracker":
        statTracker = StatTrackerScroll.get().getItem();
        statTracker.setAmount(amount);
        PlayerUtils.giveOrDropProtectedItem(target, statTracker, -1);
        target.updateInventory();
        target.sendMessage(Enchants.prefix("You've received {0}x Stat Tracker Scroll.", 1));
        sender.sendMessage(Enchants.prefix("You gave {0} {1}x Stat Tracker Scroll.", target.getName(), amount));
        break;
      default:
        onHelp(sender);
        break;
    } 
  }
  
  private Player getTarget(CommandSender sender, String name) {
    Player target = Bukkit.getPlayer(name);
    if (target == null || !target.isOnline()) {
      sender.sendMessage(ChatColor.RED + "Player not found.");
      return null;
    } 
    return target;
  }
  
  @Subcommand("testsound")
  public void testSound(Player player) {
    player.playSound(player.getLocation(), Sound.BURP, 1.0F, 1.0F);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */