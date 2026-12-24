package org.infusedpvp.features.types.gifts.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.gifts.GiftFeature;
import org.infusedpvp.features.types.gifts.data.Gift;

@CommandAlias("gift")
public class GiftCommand extends BaseCommand {
    private final GiftFeature feature;

    public GiftCommand(GiftFeature feature) {
        this.feature = feature;
    }

    @HelpCommand
    @Subcommand("help")
    public void onHelp(Player player) {
        player.sendMessage(this.feature.prefix("&cUsage: /gift <player>"));
    }

    @Default
    @CommandCompletion("@players")
    public void onGift(Player sender, OnlinePlayer targetPlayer) {
        Player target = targetPlayer.getPlayer();
        ItemStack item = sender.getItemInHand();
        if (item == null || item.getType() == Material.AIR) {
            sender.sendMessage(this.feature.prefix("&cYou must be holding an item to gift!"));
            return;
        }
        if (!target.isOnline()) {
            sender.sendMessage(this.feature.prefix("&cThat player is currently offline and cannot receive gifts."));
            return;
        }
        if (target == sender) {
            sender.sendMessage(this.feature.prefix("&cYou cannot send yourself a gift."));
            return;
        }
        Gift gift = new Gift(sender, target, item);
        gift.send();
    }
}


