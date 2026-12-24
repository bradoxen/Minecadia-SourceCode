package org.infusedpvp.features.types.partneritems;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

@CommandAlias("partneritem|givepartneritem|partner")
public class PartnerItemCommand extends BaseCommand implements Listener {
    private final PartnerItemFeature partnerItemFeature;

    @ConstructorProperties({"partnerItemFeature"})
    public PartnerItemCommand(PartnerItemFeature partnerItemFeature) {
        this.partnerItemFeature = partnerItemFeature;
    }

    @HelpCommand
    public void onHelp(CommandSender sender) {
        if (!sender.isOp()) {
            if (sender instanceof Player)
                Bukkit.dispatchCommand(sender, "partneritems");
            return;
        }
        sender.sendMessage(this.partnerItemFeature.prefix("&cUsage: /partner <name> <player> (amount=1)"));
    }

    @Default
    @CommandCompletion("@partneritems @players")
    @CommandPermission("command.abilityitems")
    public void onAbilityItem(CommandSender sender, PartnerItem partnerItem, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
        ItemStack item = partnerItem.getItem();
        item.setAmount(amount);
        Player target = targetPlayer.getPlayer();
        InvUtil.addItems(target, item);
        target.updateInventory();
        target.sendMessage(this.partnerItemFeature.prefix("You've received {0}x {1}&7!", amount, partnerItem.getDisplayName()));
        sender.sendMessage(this.partnerItemFeature.prefix("You gave {0} {1}x {2}&7.", target.getName(), amount, partnerItem.getDisplayName()));
    }

    @Subcommand("random")
    @CommandPermission("command.abilityitem")
    public void onRandom(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
        ItemStack item = this.partnerItemFeature.getManager().getRandomItemItem();
        item.setAmount(amount);
        Player target = targetPlayer.getPlayer();
        InvUtil.addItems(target, item);
        target.updateInventory();
        target.sendMessage(this.partnerItemFeature.prefix("You've received {0}x &5&lRandom Partner Item&7!", amount));
        sender.sendMessage(this.partnerItemFeature.prefix("You gave {0} {1}x &5&lRandom Partner Item&7.", target.getName(), amount));
    }
}


