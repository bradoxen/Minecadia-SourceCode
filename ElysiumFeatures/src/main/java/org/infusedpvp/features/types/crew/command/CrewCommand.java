package org.infusedpvp.features.types.crew.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;

@CommandAlias("sector|crew")
@CommandPermission("infused.admin")
public class CrewCommand extends BaseCommand {
    private final CrewFeature feature;

    public CrewCommand(CrewFeature feature) {
        this.feature = feature;
    }

    @HelpCommand
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.feature.prefix("&cUsage: /sector <set;reset> (player) (crew)"));
    }

    @CommandPermission("infused.admin")
    @Subcommand("set")
    @CommandCompletion("@players @crews @nothing")
    public void onSetSector(CommandSender sender, OnlinePlayer targetPlayer, Crew crew) {
        sender.sendMessage(this.feature.prefix("You set &b{0}&7's sector to {1}&7.", targetPlayer.getPlayer().getDisplayName(), crew.getColor() + crew.getFriendlyName()));
        this.feature.getManager().setPlayerCrew(targetPlayer.getPlayer(), crew);
    }

    @CommandPermission("infused.admin")
    @Subcommand("reset")
    @CommandCompletion("@players")
    public void onReset(CommandSender sender, OnlinePlayer target) {
        Player player = target.getPlayer();
        sender.sendMessage(this.feature.prefix("You reset &b{0}&7's crew.", player.getDisplayName()));
        this.feature.getManager().setPlayerCrew(player, null);
        player.teleport(Bukkit.getWorld("world_crew").getSpawnLocation());
        for (PotionEffect effect : player.getActivePotionEffects())
            player.removePotionEffect(effect.getType());
    }
}


