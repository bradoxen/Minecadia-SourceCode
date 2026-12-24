package org.infusedpvp.features.types.gold.command;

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
import org.infusedpvp.features.types.gold.GoldShopFeature;
import org.infusedpvp.features.types.gold.struct.GoldVoucher;
import org.infusedpvp.features.types.gold.struct.LimitedTimeDeal;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

@CommandAlias("gold|donor|gems|gemshop|goldshop")
public class GoldCommand extends BaseCommand {
    private final GoldShopFeature feature;

    public GoldCommand(GoldShopFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDefault(Player player) {
        this.feature.getManager().buildGoldMainMenu(player);
    }

    @HelpCommand("help")
    @CommandPermission("infused.admin")
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.feature.prefix("&cUsage: /gold <give;set;remove> <player> (amount)"));
    }

    @Subcommand("give")
    @CommandPermission("infused.admin")
    @CommandCompletion("@players")
    public void onGive(CommandSender sender, OnlinePlayer player, @Default("1") Integer amount) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getPlayer().getUniqueId());
        profile.setGold(profile.getGold() + amount);
        player.getPlayer().sendMessage(this.feature.prefix("You've received {0}x &e&lGold&7!", amount));
        sender.sendMessage(this.feature.prefix("You gave {0} {1}x &e&lGold&7!", player.getPlayer().getName(), amount));
    }

    @Subcommand("set")
    @CommandPermission("infused.admin")
    @CommandCompletion("@players")
    public void onSet(CommandSender sender, OnlinePlayer player, @Default("1") Integer amount) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getPlayer().getUniqueId());
        profile.setGold(amount);
        player.getPlayer().sendMessage(this.feature.prefix("Your balance has been set to {0}x &e&lGold&7!", amount));
        sender.sendMessage(this.feature.prefix("You set {0} balance to {1}x &e&lGold&7!", player.getPlayer().getName(), amount));
    }

    @Subcommand("withdraw")
    @CommandPermission("infused.admin")
    public void onWithdraw(Player player, @Optional Integer totalGold) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        totalGold = (totalGold != null && totalGold > 0) ? totalGold : profile.getGold();
        if (totalGold > 100000) {
            player.sendMessage(this.feature.prefix("&cYou can't withdraw more than 100,000⛃ at a time."));
            return;
        }
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(this.feature.prefix("&cYou must have an inventory slot open to run this command."));
            return;
        }
        if (totalGold > profile.getGold()) {
            player.sendMessage(this.feature.prefix("&cYou do not have enough gold for this withdrawal. You only have {0}⛃.", profile.getGold()));
            return;
        }
        profile.setGold(profile.getGold() - totalGold);
        player.getInventory().addItem(GoldVoucher.buildItem(totalGold));
        player.updateInventory();
        player.sendMessage(this.feature.prefix("You have acquired a Gold Voucher with &6{0}⛃.", totalGold));
    }

    @Subcommand("remove")
    @CommandPermission("infused.admin")
    @CommandCompletion("@players")
    public void onRemove(CommandSender sender, OnlinePlayer player, @Default("1") Integer amount) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getPlayer().getUniqueId());
        profile.setGold(profile.getGold() - amount);
        sender.sendMessage(this.feature.prefix("You set {0} balance to {1}x &e&lGold&7!", player.getPlayer().getName(), amount));
    }

    @Subcommand("resetdaily")
    @CommandPermission("infused.admin")
    @CommandCompletion("@players")
    public void onReset(CommandSender sender, OnlinePlayer player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getPlayer().getUniqueId());
        profile.setLastGoldRedeem(0L);
        player.getPlayer().sendMessage(this.feature.prefix("Your daily reward has been reset!"));
        sender.sendMessage(this.feature.prefix("You reset {0}'s daily reward!", player.getPlayer().getName()));
    }

    @Subcommand("setstreak")
    @CommandPermission("infused.admin")
    @CommandCompletion("@players")
    public void onSetStreak(CommandSender sender, OnlinePlayer player, @Default("0") Integer amount) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getPlayer().getUniqueId());
        profile.setGoldStreak(amount);
        player.getPlayer().sendMessage(this.feature.prefix("Your streak has been set to {0}!", amount));
        sender.sendMessage(this.feature.prefix("You set {0}'s gold streak to {1}!", player.getPlayer().getName(), amount));
    }

    @Subcommand("resetdeal")
    @CommandPermission("infused.admin")
    public void onSetDeal(CommandSender sender) {
        this.feature.getManager().setDeal(new LimitedTimeDeal(3L));
        sender.sendMessage(this.feature.prefix("You reset the currently active deals."));
    }
}


 