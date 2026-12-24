package org.infusedpvp.features.types.banknote;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.beans.ConstructorProperties;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;

@CommandAlias("givenote")
@CommandPermission("infused.admin")
public class GiveNoteCommand extends BaseCommand {
    private final BankNoteFeature bankNoteFeature;

    @ConstructorProperties({"noteSystem"})
    public GiveNoteCommand(BankNoteFeature bankNoteFeature) {
        this.bankNoteFeature = bankNoteFeature;
    }

    @HelpCommand
    public void onHelp(Player player) {
        player.sendMessage(this.bankNoteFeature.prefix("&cUsage: /givenote <player> <amount>"));
    }

    @Default
    @CommandCompletion("@players")
    public void onGiveNote(CommandSender sender, OnlinePlayer player, String amount) {
        if (BankNoteFeature.getMoneyValue(amount) <= 0 || amount.contains(".")) {
            sender.sendMessage("Insufficient amount");
            return;
        }
        InvUtil.addItems(player.getPlayer(), this.bankNoteFeature.getNote(BankNoteFeature.getMoneyValue(amount)));
        player.getPlayer().updateInventory();
        sender.sendMessage(this.bankNoteFeature.prefix("You gave {0}&7 a Bank Note with a price of &a{1}&7.", player.getPlayer().getName(), StringUtil.formatMoney(Double.parseDouble(amount))));
    }
}


