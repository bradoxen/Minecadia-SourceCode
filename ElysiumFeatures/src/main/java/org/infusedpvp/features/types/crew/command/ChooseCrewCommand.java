package org.infusedpvp.features.types.crew.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Optional;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;
import org.infusedpvp.features.types.crew.menu.SelectCrewMenu;

@CommandAlias("choosesector|choosecrew")
public class ChooseCrewCommand extends BaseCommand {
    private final CrewFeature feature;

    @ConstructorProperties({"feature"})
    public ChooseCrewCommand(CrewFeature feature) {
        this.feature = feature;
    }

    @Default
    @CommandCompletion("@crews")
    public void onDefault(Player player, @Optional Crew crew, @Default("false") boolean menu) {
        Crew crew1 = this.feature.getManager().getCrew(player);
        if (crew1 != null) {
            player.sendMessage(this.feature.prefix("&cYou already have a crew."));
            return;
        }
        if (crew == null) {
            player.sendMessage(this.feature.prefix("&cThis crew does not exist."));
            return;
        }
        if (menu) {
            new SelectCrewMenu(crew).getInventory().open(player);
            return;
        }
        this.feature.getManager().setPlayerCrew(player, crew);
        Bukkit.broadcastMessage(this.feature.prefix("&r{0}&7 has joined the {1}&7 crew.", player.getDisplayName(), crew.getColor() + crew.getFriendlyName()));
        player.teleport(Bukkit.getWorld("world").getSpawnLocation());
    }
}


