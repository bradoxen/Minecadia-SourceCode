package org.infusedpvp.features.types.event.citadel;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;

import java.beans.ConstructorProperties;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.citadel.data.Citadel;
import org.infusedpvp.features.types.event.citadel.event.CitadelCaptureEvent;

public class CitadelListener implements Listener {
    private final CitadelFeature citadelFeature;

    @ConstructorProperties({"citadelFeature"})
    public CitadelListener(CitadelFeature citadelFeature) {
        this.citadelFeature = citadelFeature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo(), from = event.getFrom();
        if (to.getBlockX() == from.getBlockX() && to.getBlockY() == from.getBlockY() && to.getBlockZ() == from.getBlockZ())
            return;
        Player player = event.getPlayer();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (!fPlayer.hasFaction())
            return;
        Citadel citadelTo = this.citadelFeature.getCitadel(to);
        if (citadelTo != null && citadelTo.getCapper() == null)
            citadelTo.setCapper(fPlayer);
        Citadel citadelFrom = this.citadelFeature.getCitadel(from);
        if (citadelFrom != null && citadelFrom != citadelTo) {
            FPlayer capper = citadelFrom.getCapper();
            if (capper != null && capper.getId().equals(fPlayer.getId())) {
                citadelFrom.setCapper(null);
                citadelFrom.getPercentage().set(0.0D);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onTeleport(PlayerTeleportEvent event) {
        onMove(event);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Citadel citadel = this.citadelFeature.getCitadel(player.getLocation());
        if (citadel == null)
            return;
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        FPlayer capper = citadel.getCapper();
        if (capper != null && capper.getId().equals(fPlayer.getId())) {
            citadel.setCapper(null);
            citadel.getPercentage().set(0.0D);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Citadel citadel = this.citadelFeature.getCitadel(player.getLocation());
        if (citadel == null)
            return;
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        FPlayer capper = citadel.getCapper();
        if (capper != null && capper.getId().equals(fPlayer.getId())) {
            citadel.setCapper(null);
            citadel.getPercentage().set(0.0D);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        Citadel citadel = this.citadelFeature.getCitadel(player.getLocation());
        if (citadel == null)
            return;
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        FPlayer capper = citadel.getCapper();
        if (capper != null && capper.getId().equals(fPlayer.getId())) {
            citadel.setCapper(null);
            citadel.getPercentage().set(0.0D);
        }
    }

    @EventHandler
    public void onCapture(CitadelCaptureEvent event) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(event.getPlayer());
        if (fPlayer == null)
            return;
        Faction faction = fPlayer.getFaction();
        if (faction == null)
            return;
        if (faction.isSystemFaction())
            return;
        FeatureManager.getInstance().getByClass(PvPTopFeature.class).getPointsManager().addPoints(faction, PointsSource.KOTH, 500);
    }
}


