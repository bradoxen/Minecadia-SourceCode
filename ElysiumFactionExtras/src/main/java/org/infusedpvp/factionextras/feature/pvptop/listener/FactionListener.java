package org.infusedpvp.factionextras.feature.pvptop.listener;

import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.event.FactionCreateEvent;
import com.massivecraft.factions.event.FactionDisbandEvent;
import com.massivecraft.factions.Faction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.manager.PointsManager;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.FeatureManager;

public class FactionListener implements Listener {

    private final PointsManager pointsManager;

    public FactionListener(PvPTopFeature topFeature) {
        this.pointsManager = topFeature.getPointsManager();
    }

    @EventHandler
    public void onFactionCreate(FactionCreateEvent event) {
        Faction faction = event.getFPlayer().getFaction();
        String factionId = faction.getId();
        pointsManager.initializeFactionPoints(factionId);
    }

    @EventHandler
    public void onFactionDisband(FactionDisbandEvent event) {
        Faction faction = event.getFaction();
        String factionId = faction.getId();
        pointsManager.removeFactionPoints(factionId);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer != null) {
            Faction victimFaction = FPlayers.getInstance().getByPlayer(victim).getFaction();
            Faction killerFaction = FPlayers.getInstance().getByPlayer(killer).getFaction();
            if (killerFaction != null) {
                pointsManager.addPoints(killerFaction, PointsSource.KILL, 1);
                killer.sendMessage(FeatureManager.getInstance().getByClass(PvPTopFeature.class).prefix("&7You have gained &b+1&7 point by killing &b{0}&7!", victim.getName()));
            }
        }
    }
}