package org.infusedpvp.features.types.event.outpost;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.infusedpvp.features.types.event.outpost.data.Outpost;

@CommandAlias("outpost")
public class OutpostCommand extends BaseCommand {
    private final OutpostFeature outpostFeature;

    @ConstructorProperties({"outpostFeature"})
    public OutpostCommand(OutpostFeature outpostFeature) {
        this.outpostFeature = outpostFeature;
    }

    @Default
    @HelpCommand
    public void onOutpost(CommandSender sender) {
        if (!sender.isOp()) {
            if (sender instanceof org.bukkit.entity.Player)
                Bukkit.dispatchCommand(sender, "outposts");
            return;
        }
        sender.sendMessage(this.outpostFeature.prefix("&cUsage: /outpost <reset;setpercentage;toggle> <outpost> (percentage)"));
    }

    @Subcommand("reset")
    @CommandCompletion("@outposts")
    @CommandPermission("command.outpost")
    public void onReset(CommandSender sender, Outpost outpost) {
        outpost.setController(null, true);
        outpost.getPlayers().clear();
        outpost.getAttacking().clear();
        outpost.getPercentage().set(0.0D);
        sender.sendMessage(this.outpostFeature.prefix("The {0} Outpost &7is now reset.", outpost.getDisplayName()));
    }

    @Subcommand("setpercentage")
    @CommandCompletion("@outposts")
    @CommandPermission("command.outpost")
    public void onSetPercentage(CommandSender sender, Outpost outpost, Double percentage) {
        outpost.getPercentage().set(percentage);
        sender.sendMessage(this.outpostFeature.prefix("The {0} Outpost &7is now at {1}%&7.", outpost.getDisplayName(), String.format("%.2f", percentage)));
    }

    @Subcommand("toggle")
    @CommandCompletion("@outposts")
    @CommandPermission("command.outpost")
    public void onToggle(CommandSender sender, Outpost outpost) {
        outpost.setEnabled(!outpost.isEnabled());
        sender.sendMessage(this.outpostFeature.prefix("The {0} Outpost &7is now {1}&7.", outpost.getDisplayName(), outpost.isEnabled() ? "&aenabled" : "&cdisabled"));
    }
}


 