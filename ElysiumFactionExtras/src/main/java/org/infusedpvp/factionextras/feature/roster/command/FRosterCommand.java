package org.infusedpvp.factionextras.feature.roster.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.struct.Role;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.factionextras.feature.roster.FRosterFeature;
import org.infusedpvp.factionextras.feature.roster.menu.FRosterMenu;
import org.infusedpvp.factionextras.feature.roster.struct.RosterFaction;

@CommandAlias("roster")
public class FRosterCommand extends BaseCommand {

    private FRosterFeature feature;

    public FRosterCommand(FRosterFeature feature) {
        this.feature = feature;
    }

    @HelpCommand()
    public void onHelp(CommandSender sender) {
        sender.sendMessage(feature.prefix("&cUsage: /roster <add:remove> <player>"));
    }

    @Default
    public void onRoster(Player player) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if(!fPlayer.hasFaction()) {
            player.sendMessage(feature.prefix("&cYou must be in a faction to use this command."));
            return;
        }
        Role role = fPlayer.getRole();
        if(role != Role.LEADER) {
            player.sendMessage(feature.prefix("&cYou must be a leader to use this command."));
            return;
        }
        new FRosterMenu(fPlayer.getFaction()).getInventory().open(player);
    }

    @Subcommand("remove")
    @CommandCompletion("@players")
    public void onRemove(Player sender, OnlinePlayer targetPlayer) {
        FPlayer senderPlayer = FPlayers.getInstance().getByPlayer(sender);
        if(!senderPlayer.hasFaction()) {
            sender.sendMessage(feature.prefix("&cYou must be in a faction to use this command."));
            return;
        }
        Role role = senderPlayer.getRole();
        if(role != Role.LEADER) {
            sender.sendMessage(feature.prefix("&cYou must be a leader to use this command."));
            return;
        }
        Player player = targetPlayer.getPlayer();
        if(player == null || !player.isOnline()) {
            sender.sendMessage(feature.prefix("&cThis player has to be online!"));
            return;
        }
        if(!feature.getManager().isOnRoster(senderPlayer.getFaction(), player)) {
            sender.sendMessage(feature.prefix("&cThis player is not on your roster!"));
            return;
        }
        feature.getManager().removePlayerFromRoster(senderPlayer.getFaction(), player);
        sender.sendMessage(feature.prefix("You removed {0} to your faction roster.", player.getName()));
    }

    @Subcommand("add")
    @CommandCompletion("@players")
    public void onAdd(Player sender, OnlinePlayer targetPlayer) {
        FPlayer senderPlayer = FPlayers.getInstance().getByPlayer(sender);
        if(!senderPlayer.hasFaction()) {
            sender.sendMessage(feature.prefix("&cYou must be in a faction to use this command."));
            return;
        }
        Role role = senderPlayer.getRole();
        if(role != Role.LEADER) {
            sender.sendMessage(feature.prefix("&cYou must be a leader to use this command."));
            return;
        }
        Player player = targetPlayer.getPlayer();
        if(player == null || !player.isOnline()) {
            sender.sendMessage(feature.prefix("&cThis player has to be online!"));
            return;
        }
        if(feature.getManager().isOnRoster(senderPlayer.getFaction(), player)) {
            sender.sendMessage(feature.prefix("&cThis player is already in your roster!"));
            return;
        }
        RosterFaction faction = feature.getManager().getLoadedFactions().get(senderPlayer.getFaction().getTag());

        feature.getManager().addPlayerToRoster(senderPlayer.getFaction(), player);
        sender.sendMessage(feature.prefix("You added {0} to your faction roster.", player.getName()));
    }
}
