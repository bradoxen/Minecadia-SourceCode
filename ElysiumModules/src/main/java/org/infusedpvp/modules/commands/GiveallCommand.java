package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("giveall")
@CommandPermission("infused.admin")
public class GiveallCommand extends BaseCommand {
  @co.aikar.commands.annotation.HelpCommand("help")
  @Default
  public void onHelp(CommandSender sender) {
    sender.sendMessage(ModulesPlugin.prefix("&cUsage: /giveall all <true:false> - one per ip."));
    sender.sendMessage(ModulesPlugin.prefix("&cUsage: /giveall random <amount> - Gives a random person an item."));
  }
  
  @Subcommand("all")
  public void onCommand(Player player, @Default("true") Boolean onePerIp) {
    ItemStack itemInHand = player.getItemInHand();
    if (itemInHand == null || itemInHand.getType() == Material.AIR) {
      player.sendMessage(ModulesPlugin.prefix("&cPlease hold a valid item in your hand."));
      return;
    } 
    String display = itemInHand.hasItemMeta() ? (itemInHand.getItemMeta().hasDisplayName() ? itemInHand.getItemMeta().getDisplayName() : itemInHand.getType().name().replace("_", " ")) : itemInHand.getType().name().replace("_", " ");
    HashMap<String, UUID> ip = new HashMap<>();
    player.sendMessage(ModulesPlugin.prefix("&7You gave everyone &a{0} &f{1}x&7!", display, itemInHand.getAmount()));
    for (Player all : Bukkit.getOnlinePlayers()) {
      if (all == player)
        continue; 
      if (onePerIp && 
        ip.containsKey(all.getAddress().getHostString())) {
        all.sendMessage(StringUtil.color("&c&l[!] &cYou can only receive 1 item per IP!"));
        all.sendMessage(StringUtil.color("&7" + Bukkit.getPlayer(ip.get(all.getAddress().getHostString())).getDisplayName() + " has received the item."));
        continue;
      } 
      ip.put(all.getAddress().getHostString(), all.getUniqueId());
      PlayerUtils.giveOrDropProtectedItem(all, player.getItemInHand(), 0);
      all.sendMessage(StringUtil.colorFormat("You have received &a{0} &f{1}x &7from &f{2}&7!", display, itemInHand.getAmount(), player.getDisplayName()));
      PlayerUtils.playSound(all, Sound.CHICKEN_EGG_POP, 0.75F);
    } 
  }
  
  @Subcommand("random")
  public void onRandom(Player player, @Default("1") Integer amount) {
    ItemStack itemInHand = player.getItemInHand();
    if (itemInHand == null || itemInHand.getType() == Material.AIR) {
      player.sendMessage(ModulesPlugin.prefix("&cPlease hold a valid item in your hand."));
      return;
    } 
    String display = itemInHand.hasItemMeta() ? (itemInHand.getItemMeta().hasDisplayName() ? itemInHand.getItemMeta().getDisplayName() : itemInHand.getType().name().replace("_", " ")) : itemInHand.getType().name().replace("_", " ");
    List<Player> onlinePlayers = new ArrayList<>(Bukkit.getOnlinePlayers());
    onlinePlayers.remove(player);
    Collections.shuffle(onlinePlayers);
    int numToGive = Math.min(amount, onlinePlayers.size());
    List<Player> toGive = onlinePlayers.subList(0, numToGive);
    Bukkit.broadcastMessage(StringUtil.colorFormat("{0}&7 has randomly given away &a{1} &f{2}x&7 to &f{3} &7lucky " + ((amount == 1) ? "Person" : "People") + "!", player.getDisplayName(), display, itemInHand.getAmount(), amount));
    for (Player lucky : toGive) {
      Bukkit.broadcastMessage("• " + lucky.getDisplayName());
      PlayerUtils.giveOrDropProtectedItem(lucky, itemInHand, 30);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */