package org.infusedpvp.features.types.balloons.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;

@CommandAlias("balloon")
@CommandPermission("infused.admin")
public class BalloonCommand extends BaseCommand {
    private final BalloonFeature feature;

    public BalloonCommand(BalloonFeature feature) {
        this.feature = feature;
    }

    @HelpCommand("help")
    public void onHelp(Player player) {
        player.sendMessage(this.feature.prefix("&cUsage: /balloon <give;list> <item> <player>"));
    }

    @Subcommand("list")
    public void onList(Player player) {
        player.sendMessage(this.feature.prefix("&7Available Balloons"));
        for (Balloon balloon : this.feature.getManager().getRegisteredBalloons())
            player.sendMessage(this.feature.prefix(" - " + balloon.getDisplayName()));
    }

    @Subcommand("give")
    @CommandCompletion("@balloons @players")
    public void onGive(CommandSender sender, Balloon item, OnlinePlayer targetPlayer) {
        Player target;
        if (targetPlayer != null) {
            target = targetPlayer.getPlayer();
        } else {
            target = (Player) sender;
        }
        target.getInventory().addItem(item.getBalloonItemAsItem());
        target.sendMessage(this.feature.prefix("&7You've received the {0} &7!", item.getDisplayName()));
        if (target != sender)
            sender.sendMessage(this.feature.prefix("&7You've given {0} the {1} &7!", target.getName(), item.getDisplayName()));
    }
}


 