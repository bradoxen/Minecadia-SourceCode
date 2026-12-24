package org.infusedpvp.inventorypets.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CatchUnknown;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.items.FounderCollar;
import org.infusedpvp.inventorypets.items.MaxedPetCandy;
import org.infusedpvp.inventorypets.items.ShinyScroll;
import org.infusedpvp.inventorypets.items.PetCandy;
import org.infusedpvp.inventorypets.items.PetCollar;
import org.infusedpvp.inventorypets.items.PetHolster;
import org.infusedpvp.inventorypets.items.PetSocket;
import org.infusedpvp.inventorypets.items.PetSteak;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetEgg;
import org.infusedpvp.inventorypets.struct.PetTier;

@CommandAlias("pet")
public class PetCommand extends BaseCommand {
  private final PetsPlugin plugin;
  
  public PetCommand(PetsPlugin plugin) {
    this.plugin = plugin;
  }
  
  @HelpCommand
  @CatchUnknown
  @Subcommand("help")
  public void onHelp(CommandSender sender) {
    if (!sender.isOp()) {
      if (sender instanceof Player)
        Bukkit.dispatchCommand(sender, "pets"); 
      return;
    } 
    sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&cUsage: /pet <egg|pet|collar|candy> <pet|tier> <player>"));
  }
  
  @Subcommand("socket")
  @CommandCompletion("@players")
  @CommandPermission("command.givepet")
  public void onSocket(CommandSender sender, OnlinePlayer targetPlayer) {
    Player target = targetPlayer.getPlayer();
    ItemStack itemStack = PetSocket.build();
    target.getInventory().addItem(itemStack);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received a Pet Socket&7!"));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given a Pet Socket&7!"));
  }
  
  @Subcommand("holster")
  @CommandCompletion("@players")
  @CommandPermission("command.givepet")
  public void onHolster(CommandSender sender, OnlinePlayer targetPlayer) {
    Player target = targetPlayer.getPlayer();
    ItemStack itemStack = PetHolster.build();
    target.getInventory().addItem(itemStack);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received a Pet Holster&7!"));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given a Pet Holster&7!"));
  }
  
  @Subcommand("egg")
  @CommandCompletion("@petTiers @players")
  @CommandPermission("command.givepet")
  public void onEgg(CommandSender sender, PetTier petTier, OnlinePlayer targetPlayer, @Default("10") Integer hatchTime) {
    Player target = targetPlayer.getPlayer();
    PetEgg petEgg = new PetEgg(target, petTier, 0);
    petEgg.setHatchTime(hatchTime);
    ItemStack itemStack = petEgg.getItem();
    target.getInventory().addItem(itemStack);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received a {0}&l{1} Pet Egg&7!", petTier.getColor(), petTier.getName()));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given &b{0}&7 a {1}&l{2} Pet Egg&7!", target.getName(), petTier.getColor(), petTier.getName()));
  }
  
  @Subcommand("pet")
  @CommandCompletion("@pets @players")
  @CommandPermission("command.givepet")
  public void onPet(CommandSender sender, InventoryPet pet, OnlinePlayer targetPlayer, @Default("1") Integer level, @Default("0") Integer xp, @Default("false") Boolean mutated) {
    if (mutated && !pet.isCanMutate()) {
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&cYou cannot make a pet mutated that cannot mutate."));
      return;
    } 
    Player target = targetPlayer.getPlayer();
    ItemStack itemStack = pet.buildPet(level, xp, false, false, mutated);
    target.getInventory().addItem(itemStack);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received a {0} Pet&7!", StringUtil.color(pet.getPetTier().getColor() + "&l" + pet.getDisplayName())));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given &b{0}&7 a {1} Pet&7!", target.getName(), StringUtil.color(pet.getPetTier().getColor() + "&l" + pet.getDisplayName())));
  }
  
  @Subcommand("collar")
  @CommandPermission("command.givepet")
  public void onCollar(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount, @Default("false") Boolean founder) {
    Player target = targetPlayer.getPlayer();
    ItemBuilder itemBuilder = new ItemBuilder(PetCollar.getCollar()).amount(amount);
    if (founder) {
      itemBuilder = new ItemBuilder(FounderCollar.getCollar()).amount(amount);
      target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received {0}x &4&lFounder Pet Collar&7!", amount));
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given &b{0}&7 {1}x &4&lFounder Pet Collar&7!", target.getName(), amount));
      target.getInventory().addItem(itemBuilder);
      return;
    } 
    target.getInventory().addItem(itemBuilder);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received {0}x &6&lPet Collar&7!", amount));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given &b{0}&7 {1}x &6&lPet Collar&7!", target.getName(), amount));
  }
  
  @Subcommand("shiny")
  @CommandPermission("command.givepet")
  public void onScroll(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
    Player target = targetPlayer.getPlayer();
    ItemBuilder itemBuilder = new ItemBuilder(ShinyScroll.getScroll()).amount(amount);
    target.getInventory().addItem(itemBuilder);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received {0}x &6&lShiny Scroll&7!", amount));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given &b{0}&7 {1}x &6&lShiny Scroll&7!", target.getName(), amount));
  }
  
  @Subcommand("candy")
  @CommandPermission("command.givepet")
  public void onCandy(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount, @Default("false") boolean maxed) {
    Player target = targetPlayer.getPlayer();
    ItemBuilder itemBuilder = new ItemBuilder(PetCandy.getCandy()).amount(amount);
    if (maxed)
      itemBuilder = new ItemBuilder(MaxedPetCandy.getCandy()).amount(amount); 
    target.getInventory().addItem(itemBuilder);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received {0}x &a&lPet Candy&7!", amount));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given &b{0}&7 {1}x &a&lPet Candy&7!", target.getName(), amount));
  }
  
  @Subcommand("steak")
  @CommandPermission("command.givepet")
  public void onSteak(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
    Player target = targetPlayer.getPlayer();
    ItemBuilder itemBuilder = new ItemBuilder(PetSteak.getSteak()).amount(amount);
    target.getInventory().addItem(itemBuilder);
    target.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've received {0}x &e&lPet Steak&7!", amount));
    if (target != sender)
      sender.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&7You've given &b{0}&7 {1}x &e&lPet Steak&7!", target.getName(), amount));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */