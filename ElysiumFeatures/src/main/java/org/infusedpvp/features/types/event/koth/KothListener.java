package org.infusedpvp.features.types.event.koth;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;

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
import org.infusedpvp.features.types.event.koth.data.Koth;

public class KothListener implements Listener {
    private final KothFeature kothSystem;

    @ConstructorProperties({"kothFeature"})
    public KothListener(KothFeature kothFeature) {
        this.kothSystem = kothFeature;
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

        Koth kothTo = this.kothSystem.getKoth(to);
        if (kothTo != null && kothTo.getCapper() == null)
            kothTo.setCapper(fPlayer);

        Koth kothFrom = this.kothSystem.getKoth(from);

        if (kothFrom != null && kothFrom != kothTo) {
            FPlayer capper = kothFrom.getCapper();
            if (capper != null && capper.getId().equals(fPlayer.getId())) {
                kothFrom.setCapper(null);
                kothFrom.getPercentage().set(0.0D);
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
        Koth koth = this.kothSystem.getKoth(player.getLocation());

        if (koth == null)
            return;

        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        FPlayer capper = koth.getCapper();

        if (capper != null && capper.getId().equals(fPlayer.getId())) {
            koth.setCapper(null);
            koth.getPercentage().set(0.0D);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        Koth koth = this.kothSystem.getKoth(player.getLocation());
        if (koth == null)
            return;

        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        FPlayer capper = koth.getCapper();

        if (capper != null && capper.getId().equals(fPlayer.getId())) {
            koth.setCapper(null);
            koth.getPercentage().set(0.0D);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        Koth koth = this.kothSystem.getKoth(player.getLocation());

        if (koth == null)
            return;

        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        FPlayer capper = koth.getCapper();

        if (capper != null && capper.getId().equals(fPlayer.getId())) {
            koth.setCapper(null);
            koth.getPercentage().set(0.0D);
        }
    }
}


 