package org.infusedpvp.factionextras.feature.roster;

import com.massivecraft.factions.Faction;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.roster.command.FRosterCommand;
import org.infusedpvp.factionextras.feature.roster.data.RosterConfig;
import org.infusedpvp.factionextras.feature.roster.data.RosterSave;
import org.infusedpvp.factionextras.feature.roster.listener.RosterListener;
import org.infusedpvp.factionextras.feature.roster.manager.FRosterManager;
import org.infusedpvp.features.Feature;

@Getter
public class FRosterFeature extends Feature {

    private FRosterManager manager;
    private RosterConfig config;
    private RosterSave rosters;

    public FRosterFeature() {
        super("Roster", "&b&lRoster &8➼ &7");
    }

    @Override
    public void onEnable() {
        config = new RosterConfig();
        rosters = new RosterSave();
        manager = new FRosterManager(this);
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new FRosterCommand(this));
        Bukkit.getPluginManager().registerEvents(new RosterListener(this), FactionExtras.getInstance());
    }
}
