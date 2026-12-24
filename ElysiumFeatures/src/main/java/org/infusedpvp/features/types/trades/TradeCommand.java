package org.infusedpvp.features.types.trades;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.types.trades.data.Trade;
import org.infusedpvp.features.types.trades.data.TradeRequest;

@CommandAlias("trade")
public class TradeCommand extends BaseCommand {
    private final TradeFeature tradeFeature;

    public TradeCommand(TradeFeature tradeFeature) {
        this.tradeFeature = tradeFeature;
    }

    @HelpCommand
    @Subcommand("help")
    public void onHelp(Player player) {
        player.sendMessage(this.tradeFeature.prefix("&cUsage: /trade <player> (accept:decline)"));
    }

    @Default
    @CommandCompletion("@players")
    public void onTrade(Player player, OnlinePlayer targetPlayer) {
        if (targetPlayer.getPlayer() == null) {
            player.sendMessage(this.tradeFeature.prefix("&cThe requested user is offline."));
            return;
        }

        if (targetPlayer.getPlayer().getName().equals(player.getName())) {
            player.sendMessage(this.tradeFeature.prefix("You may not /trade yourself."));
            return;
        }

        if (LocUtil.canPvp(player, player.getLocation()) || LocUtil.canPvp(targetPlayer.getPlayer(), targetPlayer.getPlayer().getLocation())) {
            player.sendMessage(this.tradeFeature.prefix("Both players must be in pvp-disabled areas to use this command."));
            return;
        }

        if (player.getLocation().getWorld() != targetPlayer.getPlayer().getWorld()) {
            player.sendMessage(this.tradeFeature.prefix("You must be between 10 blocks of " + targetPlayer.getPlayer().getName() + " to send a trade."));
            return;
        }

        if (player.getLocation().distance(targetPlayer.getPlayer().getLocation()) > 10.0D) {
            player.sendMessage(this.tradeFeature.prefix("You must be between 10 blocks of " + targetPlayer.getPlayer().getName() + " to send a trade."));
            return;
        }

        if (TradeRequest.getRequest(player) != null) {
            player.sendMessage(this.tradeFeature.prefix("You have already sent " + targetPlayer.getPlayer().getName() + " a request."));
            return;
        }

        if (Trade.getActiveTrade(player) != null || Trade.getActiveTrade(targetPlayer.getPlayer()) != null) {
            player.sendMessage(this.tradeFeature.prefix("You may not trade during an active trade."));
            return;
        }

        TradeRequest request = new TradeRequest(player, targetPlayer.getPlayer());
        player.sendMessage(this.tradeFeature.prefix("&7You have sent a trade request to {0}&7.", targetPlayer.getPlayer().getName()));

        request.send();
    }

    @Subcommand("accept")
    @CommandCompletion("@players")
    public void onAccept(Player player, OnlinePlayer target) {
        if (!target.getPlayer().isOnline() || target.getPlayer() == null) {
            player.sendMessage(this.tradeFeature.prefix("&cThe requested user is offline."));
            return;
        }

        TradeRequest request = TradeRequest.getRequest(target.getPlayer());

        if (request == null)
            return;

        if (request.isExpired() || request.isInvalid()) {
            player.sendMessage(this.tradeFeature.prefix("&cThe trade request is invalid."));
            return;
        }

        request.accept();
    }

    @Subcommand("deny")
    @CommandCompletion("@players")
    public void onDeny(Player player, OnlinePlayer target) {
        if (!target.getPlayer().isOnline() || target.getPlayer() == null) {
            player.sendMessage(this.tradeFeature.prefix("&cThe requested user is offline."));
            return;
        }

        TradeRequest request = TradeRequest.getRequest(target.getPlayer());
        if (request == null)
            return;

        if (request.isExpired() || request.isInvalid()) {
            player.sendMessage(this.tradeFeature.prefix("&cThe trade request is invalid."));
            return;
        }

        request.decline();
    }

    private Player getTarget(CommandSender sender, String name) {
        Player target = Bukkit.getPlayer(name);
        if (target == null || !target.isOnline() || (sender instanceof Player && !((Player) sender).canSee(target))) {
            sender.sendMessage(ChatColor.RED + "Player not found.");
            return null;
        }
        return target;
    }
}


 