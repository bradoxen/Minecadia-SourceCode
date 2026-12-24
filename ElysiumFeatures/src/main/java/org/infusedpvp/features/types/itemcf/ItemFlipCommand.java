package org.infusedpvp.features.types.itemcf;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.Pair;
import org.infusedpvp.features.types.itemcf.data.ItemFlipRequest;
import org.infusedpvp.features.types.itemcf.data.ItemFlipWager;
import org.infusedpvp.features.types.itemcf.data.WagerCache;

@CommandAlias("itemflip|if|icf")
public class ItemFlipCommand extends BaseCommand {
    private final ItemFlipFeature itemFlipFeature;

    public ItemFlipCommand(ItemFlipFeature itemFlipFeature) {
        this.itemFlipFeature = itemFlipFeature;
    }

    @HelpCommand
    @Subcommand("help")
    public void onHelp(Player player) {
        player.sendMessage(this.itemFlipFeature.prefix("&cUsage: /itemflip <player:history> (accept:decline)"));
    }

    @Default
    @CommandCompletion("@players")
    public void onItemFlip(Player player, OnlinePlayer targetPlayer) {
        if (targetPlayer.getPlayer() == null) {
            player.sendMessage(this.itemFlipFeature.prefix("&cThe requested user is offline."));
            return;
        }
        if (targetPlayer.getPlayer().getName().equals(player.getName())) {
            player.sendMessage(this.itemFlipFeature.prefix("You may not /icf yourself."));
            return;
        }
        if (LocUtil.canPvp(player, player.getLocation()) || LocUtil.canPvp(targetPlayer.getPlayer(), targetPlayer.getPlayer().getLocation())) {
            player.sendMessage(this.itemFlipFeature.prefix("Both players must be in pvp-disabled areas to use this command."));
            return;
        }
        if (player.getLocation().getWorld() != targetPlayer.getPlayer().getWorld()) {
            player.sendMessage(this.itemFlipFeature.prefix("You must be between 10 blocks of " + targetPlayer.getPlayer().getName() + " to send an icf."));
            return;
        }
        if (player.getLocation().distance(targetPlayer.getPlayer().getLocation()) > 10.0D) {
            player.sendMessage(this.itemFlipFeature.prefix("You must be between 10 blocks of " + targetPlayer.getPlayer().getName() + " to send an icf."));
            return;
        }
        if (ItemFlipRequest.getRequest(player) != null) {
            player.sendMessage(this.itemFlipFeature.prefix("You have already sent " + targetPlayer.getPlayer().getName() + " a request."));
            return;
        }
        if (ItemFlipWager.getActiveWager(player) != null || ItemFlipWager.getActiveWager(targetPlayer.getPlayer()) != null) {
            player.sendMessage(this.itemFlipFeature.prefix("You may not icf during an active icf."));
            return;
        }
        ItemFlipRequest request = new ItemFlipRequest(player, targetPlayer.getPlayer());
        player.sendMessage(this.itemFlipFeature.prefix("&7You have sent an icf request to {0}&7.", targetPlayer.getPlayer().getName()));
        request.send();
    }

    @Subcommand("accept")
    @CommandCompletion("@players")
    public void onAccept(Player player, OnlinePlayer target) {
        if (!target.getPlayer().isOnline() || target.getPlayer() == null) {
            player.sendMessage(this.itemFlipFeature.prefix("&cThe requested user is offline."));
            return;
        }
        ItemFlipRequest request = ItemFlipRequest.getRequest(target.getPlayer());
        if (request == null)
            return;
        if (request.isExpired() || request.isInvalid()) {
            player.sendMessage(this.itemFlipFeature.prefix("&cThe Item Flip Request is invalid."));
            return;
        }
        request.accept();
    }

    @Subcommand("deny")
    @CommandCompletion("@players")
    public void onDeny(Player player, OnlinePlayer target) {
        if (!target.getPlayer().isOnline() || target.getPlayer() == null) {
            player.sendMessage(this.itemFlipFeature.prefix("&cThe requested user is offline."));
            return;
        }
        ItemFlipRequest request = ItemFlipRequest.getRequest(target.getPlayer());
        if (request == null)
            return;
        if (request.isExpired() || request.isInvalid()) {
            player.sendMessage(this.itemFlipFeature.prefix("&cThe Item Flip Request is invalid."));
            return;
        }
        request.decline();
    }

    @Subcommand("rig")
    @CommandPermission("infused.admin")
    public void onRig(Player sender, OnlinePlayer onlinePlayer, int duration, int chance) {
        if (onlinePlayer == null)
            return;
        sender.sendMessage(this.itemFlipFeature.prefix("You have rigged &f{0}'s&7 icf for &f{1} minutes&7 with a chance of &f{2}&7!", onlinePlayer.getPlayer().getName(), duration, chance));
        if (this.itemFlipFeature.isRigged(onlinePlayer.getPlayer().getUniqueId()))
            this.itemFlipFeature.getIcfRig().remove(onlinePlayer.getPlayer().getUniqueId());
        this.itemFlipFeature.getIcfRig().put(onlinePlayer.getPlayer().getUniqueId(), new Pair<>(chance, duration));
        RunnableBuilder.bind(() -> this.itemFlipFeature.getIcfRig().remove(onlinePlayer.getPlayer().getUniqueId())).runAsyncTimer(20L, duration * 60L);
    }

    @Subcommand("history")
    public void onHistory(Player player) {
        WagerCache.openMenu(player);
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


 