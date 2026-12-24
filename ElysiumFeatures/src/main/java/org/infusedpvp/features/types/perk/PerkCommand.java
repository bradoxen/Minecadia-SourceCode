package org.infusedpvp.features.types.perk;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.beans.ConstructorProperties;

import org.bukkit.command.CommandSender;
import org.infusedpvp.features.types.perk.data.PerkType;

@CommandAlias("perk|giveperk")
@CommandPermission("command.giveperk")
public class PerkCommand extends BaseCommand {
    private final PerkFeature perkFeature;

    @ConstructorProperties({"perkFeature"})
    public PerkCommand(PerkFeature perkFeature) {
        this.perkFeature = perkFeature;
    }

    @HelpCommand
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.perkFeature.prefix("&cUsage: /perk <name> <player>"));
    }

    @Default
    @CommandCompletion("@perks @players")
    public void onGivePerk(CommandSender sender, PerkType perk, OnlinePlayer targetPlayer) {
        perk.giveItemToPlayer(sender, targetPlayer.getPlayer());
    }
}


