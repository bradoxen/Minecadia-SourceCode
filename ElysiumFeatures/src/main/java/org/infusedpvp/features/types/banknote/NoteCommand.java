package org.infusedpvp.features.types.banknote;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;

import java.beans.ConstructorProperties;

import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;

@CommandAlias("withdraw|banknote|bn")
public class NoteCommand extends BaseCommand {
    private final BankNoteFeature bankNoteFeature;

    @ConstructorProperties({"noteSystem"})
    public NoteCommand(BankNoteFeature bankNoteFeature) {
        this.bankNoteFeature = bankNoteFeature;
    }

    @HelpCommand
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.bankNoteFeature.prefix("&cUsage: /withdraw <amount>"));
    }

    @Default
    public void onWithdraw(Player player, String amount) {
        double realAmount = BankNoteFeature.getMoneyValue(amount);
        if (amount.contains(".")) {
            player.sendMessage(this.bankNoteFeature.prefix("&cInsufficient amount."));
            return;
        }
        if (realAmount < 1.0D) {
            player.sendMessage(this.bankNoteFeature.prefix("&cYou must enter an amount greater than $1."));
            return;
        }
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(this.bankNoteFeature.prefix("&cYou must have an inventory slot open to run this command."));
            return;
        }
        if (!CommonsPlugin.getInstance().getEconomy().has(player, realAmount)) {
            player.sendMessage(this.bankNoteFeature.prefix(StringUtil.insufficientBalanceMessage(player, realAmount, "to withdraw")));
            return;
        }
        CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, realAmount);
        InvUtil.addItems(player, this.bankNoteFeature.getNote(realAmount));
        player.updateInventory();
        player.sendMessage(this.bankNoteFeature.prefix("You have acquired a Bank Note with a price of &a{0}&7.", StringUtil.formatMoney(realAmount)));
        PlayerUtils.playSound(player, Sound.BAT_TAKEOFF, 0.75F);
    }
}


