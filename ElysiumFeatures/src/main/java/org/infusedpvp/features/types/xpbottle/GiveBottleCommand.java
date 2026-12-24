package org.infusedpvp.features.types.xpbottle;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.beans.ConstructorProperties;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.inventory.InvUtil;

@CommandAlias("givebottle")
@CommandPermission("command.givebottle")
public class GiveBottleCommand extends BaseCommand {
    private final XPBottleFeature XPBottleFeature;

    @ConstructorProperties({"XPBottleFeature"})
    public GiveBottleCommand(XPBottleFeature xPBottleFeature) {
        this.XPBottleFeature = xPBottleFeature;
    }

    @HelpCommand
    public void onHelp(Player player) {
        player.sendMessage(this.XPBottleFeature.prefix("&cUsage: /givebottle <player> <amount>"));
    }

    @Default
    @CommandCompletion("@players")
    public void onGiveBottle(CommandSender sender, OnlinePlayer player, Integer amount) {
        if (amount <= 0) {
            sender.sendMessage(ChatColor.RED + "Insufficient amount!");
            return;
        }
        InvUtil.addItems(player.getPlayer(), this.XPBottleFeature.getBottle(amount, player.getPlayer().getName()));
        player.getPlayer().updateInventory();
        sender.sendMessage(this.XPBottleFeature.prefix("You gave {0}&7 an XP bottle with &a{1} XP&7.", player.getPlayer().getName(), amount));
    }
}


