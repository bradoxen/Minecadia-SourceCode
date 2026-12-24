package org.infusedpvp.factionextras.feature.pvptop.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.CommandIssuer;
import co.aikar.commands.annotation.*;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import org.bukkit.entity.Player;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.inventory.PvPTopInventory;
import org.infusedpvp.factionextras.feature.pvptop.manager.PointsManager;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;

import java.util.List;
import java.util.stream.Collectors;

@CommandAlias("pvptop")
public class PvPTopCommand extends BaseCommand {

    private final PvPTopFeature plugin;

    public PvPTopCommand(PvPTopFeature plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onPvPTop(Player player) {
        PointsManager pointsManager = plugin.getPointsManager();

        List<Faction> topFactions = Factions.getInstance().getAllFactions().stream()
                .filter(faction -> !faction.isSystemFaction())
                .sorted((f1, f2) -> Integer.compare(pointsManager.getTotalPoints(f2), pointsManager.getTotalPoints(f1)))
                .limit(18)
                .collect(Collectors.toList());

        new PvPTopInventory(topFactions, pointsManager).getInventory().open(player);
    }

    @Subcommand("add")
    @CommandPermission("pvptop.manage")
    @CommandCompletion("@factions @nothing @pointsources")
    public void onAddPoints(CommandIssuer sender, String factionName, int amount, PointsSource source) {
        if (sender.isPlayer()) {
            Faction faction = Factions.getInstance().getByTag(factionName);
            if (faction == null) return;
            plugin.getPointsManager().addPoints(faction, source, amount);
            sender.sendMessage("Added " + amount + " points to faction " + factionName + " from " + source);
        } else {
            sender.sendMessage("Only players can use this command.");
        }
    }
}