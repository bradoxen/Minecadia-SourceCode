package org.infusedpvp.factionextras.feature.pvptop;

import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.printer.command.PrinterCommand;
import org.infusedpvp.factionextras.feature.printer.data.PrinterFile;
import org.infusedpvp.factionextras.feature.printer.listener.PrinterListener;
import org.infusedpvp.factionextras.feature.printer.manager.PrinterManager;
import org.infusedpvp.factionextras.feature.pvptop.command.PvPTopCommand;
import org.infusedpvp.factionextras.feature.pvptop.listener.FactionListener;
import org.infusedpvp.factionextras.feature.pvptop.manager.PointsManager;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.Feature;

import java.util.Arrays;
import java.util.stream.Collectors;

@Getter
@Setter
public class PvPTopFeature extends Feature {

    private PointsManager pointsManager;

    public PvPTopFeature() {
        super("PvPTop", "&a&lPvP Top &8➼ &7");
    }

    @Override
    public void onEnable() {
        pointsManager = new PointsManager(FactionExtras.getInstance());
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new PvPTopCommand(this));
        FactionExtras.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("pointsources", c -> Arrays.stream(PointsSource.values())
                .map(PointsSource::name)
                .collect(Collectors.toList()));
        FactionExtras.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("factions", c -> Factions.getInstance().getAllFactions().stream()
                .map(Faction::getTag)
                .collect(Collectors.toList()));
        Bukkit.getPluginManager().registerEvents(new FactionListener(this), FactionExtras.getInstance());
    }

    @Override
    public void onDisable() {
        pointsManager.saveFactionPoints();

    }
}
