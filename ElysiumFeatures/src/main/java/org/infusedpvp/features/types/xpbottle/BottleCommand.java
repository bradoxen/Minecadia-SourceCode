package org.infusedpvp.features.types.xpbottle;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Optional;
import com.earth2me.essentials.craftbukkit.SetExpFix;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.inventory.InvUtil;

@CommandAlias("bottle|xpbottle")
@CommandPermission("command.bottle")
public class BottleCommand extends BaseCommand {
    private final XPBottleFeature XPBottleFeature;

    @ConstructorProperties({"bottleSystem"})
    public BottleCommand(XPBottleFeature xPBottleFeature) {
        this.XPBottleFeature = xPBottleFeature;
    }

    @HelpCommand
    public void onHelp(Player player) {
        player.sendMessage(this.XPBottleFeature.prefix("&cUsage: /xpbottle <amount;all>"));
    }

    @Default
    public void onWithdraw(Player player, @Optional Integer totalXp) {
        totalXp = (totalXp != null && totalXp > 0) ? totalXp : SetExpFix.getTotalExperience(player);
        if (totalXp < 50) {
            player.sendMessage(this.XPBottleFeature.prefix("&cYou must withdraw more than 50 experience points at a time."));
            return;
        }
        if (totalXp > 5000000) {
            player.sendMessage(this.XPBottleFeature.prefix("&cYou can't withdraw more than 5,000,000 experience points at a time."));
            return;
        }
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(this.XPBottleFeature.prefix("&cYou must have an inventory slot open to run this command."));
            return;
        }
        int playerXp = SetExpFix.getTotalExperience(player);
        if (totalXp > playerXp) {
            player.sendMessage(this.XPBottleFeature.prefix("&cYou do not have enough experience for this withdrawal. You only have {0} XP.", playerXp));
            return;
        }
        SetExpFix.setTotalExperience(player, playerXp - totalXp);
        InvUtil.addItems(player, this.XPBottleFeature.getBottle(totalXp, player.getName()));
        player.updateInventory();
        player.sendMessage(this.XPBottleFeature.prefix("You have acquired an XP Bottle with &a{0} &7XP.", totalXp));
    }
}


