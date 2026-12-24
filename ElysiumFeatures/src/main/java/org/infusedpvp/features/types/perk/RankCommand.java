package org.infusedpvp.features.types.perk;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.infusedpvp.features.types.perk.data.RankType;

@CommandAlias("giverank")
@CommandPermission("command.giveperk")
public class RankCommand extends BaseCommand {
    private final PerkFeature perkFeature;

    public RankCommand(PerkFeature perkFeature) {
        this.perkFeature = perkFeature;
    }

    @HelpCommand
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.perkFeature.prefix("&cUsage: /giverank <name> <player>"));
    }

    @Default
    @CommandCompletion("@ranks @players")
    public void onGivePerk(CommandSender sender, RankType rankType, OnlinePlayer targetPlayer) {
        rankType.giveItemToPlayer(sender, targetPlayer.getPlayer());
    }
}


