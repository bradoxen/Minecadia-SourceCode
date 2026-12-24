package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.menus.GiveawayMenu;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.tasks.GiveawayTask;

@CommandAlias("giveaway|giveaways|raffles")
public class GiveawayCommand extends BaseCommand {
  private final ModulesPlugin plugin;
  
  public GiveawayCommand(ModulesPlugin plugin) {
    this.plugin = plugin;
    ModulesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("@giveaways", q -> 
        
        plugin.getGiveawayManager().getActiveGiveaways().stream().map(GiveawayTask::getIdentifier).collect(Collectors.toList()));
  }
  
  @Default
  public void onDefault(Player player) {
    if (player.hasPermission("infused.admin")) {
      player.sendMessage(ModulesPlugin.prefix("&f/giveaway create <identifier> <time> &7- &bcreates a giveaway."));
      player.sendMessage(ModulesPlugin.prefix(" &f/giveaway cancel <identifier> &7- &bcancels the provided giveaway."));
      player.sendMessage(ModulesPlugin.prefix(" &f/giveaway open &7- &bopens the giveaway menu.."));
      return;
    } 
    GiveawayMenu menu = new GiveawayMenu();
    menu.getInventory().open(player);
  }
  
  @Subcommand("open")
  public void onOpen(Player player) {
    GiveawayMenu menu = new GiveawayMenu();
    menu.getInventory().open(player);
  }
  
  @Subcommand("join")
  @CommandCompletion("@giveaways")
  public void onJoin(Player player, GiveawayTask task) {
    if (task.getPlayers().contains(player.getUniqueId())) {
      player.sendMessage(StringUtil.color(ModulesPlugin.prefix("&cYou are already entered in the giveaway!")));
      return;
    } 
    player.sendMessage(StringUtil.color(ModulesPlugin.prefix("&aYou have entered the giveaway!")));
    PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.5F);
    task.addPlayer(player);
  }
  
  @CommandPermission("infused.admin")
  @Subcommand("cancel|delete")
  @CommandCompletion("@giveaways")
  public void onCancel(Player player, GiveawayTask task) {
    player.sendMessage(ModulesPlugin.prefix("You have successfully &c&lCANCELED &7The &f'{0}' &7Giveaway", task.getIdentifier()));
    this.plugin.getGiveawayManager().cancelGiveaway(task);
  }
  
  @CommandPermission("infused.admin")
  @Subcommand("create")
  public void onCancel(Player player, String internalName, @Default("60") int time) {
    ItemStack hand = player.getItemInHand();
    if (hand == null || hand.getType().equals(Material.AIR)) {
      player.sendMessage(ModulesPlugin.prefix("&cYou must be holding a valid item!"));
      return;
    } 
    GiveawayTask task = this.plugin.getGiveawayManager().getByName(internalName);
    if (task != null) {
      player.sendMessage(ModulesPlugin.prefix("&cA giveaway with that internal name is already active!"));
      return;
    } 
    this.plugin.getGiveawayManager().createGiveaway(player, hand, time, internalName);
    player.sendMessage(ModulesPlugin.prefix("You have successfully &a&lCREATED &7The &f'{0}' &7Giveaway! &f({1})", internalName, time));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */