package org.infusedpvp.features.types.regions.listeners;

import com.massivecraft.factions.util.CC;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.regions.events.EnterRegionEvent;
import org.infusedpvp.features.types.regions.events.LeaveRegionEvent;
import org.infusedpvp.features.types.regions.events.OptimizedMoveEvent;

public class RegionListener implements Listener {
    private final FeaturesPlugin plugin;

    public static HashMap<UUID, Set<ProtectedRegion>> playerRegions = new HashMap<>();

    public RegionListener(FeaturesPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location locFrom = event.getFrom();
        Location locTo = event.getTo();
        if (locFrom.getBlockX() == locTo.getBlockX() && locFrom.getBlockY() == locTo.getBlockY() && locFrom.getBlockZ() == locTo.getBlockZ())
            return;
        Player player = event.getPlayer();
        updatePlayerRegions(player, event);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        updatePlayerRegions(event.getPlayer());
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        Bukkit.getScheduler().runTaskLater(this.plugin, () -> updatePlayerRegions(event.getPlayer()), 2L);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        updatePlayerRegions(event.getPlayer());
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        wipePlayerRegions(event.getPlayer());
    }

    @EventHandler
    public void onWorldChange(PlayerQuitEvent event) {
        Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            wipePlayerRegions(event.getPlayer());
            updatePlayerRegions(event.getPlayer());
        }, 2L);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.hasBlock() && event.getClickedBlock().getType() == org.bukkit.Material.ANVIL) {
            event.getPlayer().sendMessage(CC.translate("&cAnvils are currently disabled."));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onKick(PlayerKickEvent event) {
        wipePlayerRegions(event.getPlayer());
    }

    public void updatePlayerRegions(Player player) {
        Location loc = player.getLocation();
        Set<ProtectedRegion> currentRegions = new HashSet<>(Objects.requireNonNull(this.plugin.getWorldGuardUtils().getRegionSet(loc)).getRegions());
        Set<ProtectedRegion> cachedRegions = playerRegions.computeIfAbsent(player.getUniqueId(), k -> new HashSet());
        Iterator<ProtectedRegion> cachedIt = cachedRegions.iterator();
        while (cachedIt.hasNext()) {
            ProtectedRegion cachedRegion = cachedIt.next();
            if (!currentRegions.remove(cachedRegion)) {
                cachedIt.remove();
                LeaveRegionEvent leaveRegionEvent = new LeaveRegionEvent(player, cachedRegion, cachedRegion.getId());
                Bukkit.getPluginManager().callEvent(leaveRegionEvent);
            }
        }
        for (ProtectedRegion currentRegion : currentRegions) {
            EnterRegionEvent enterRegionEvent = new EnterRegionEvent(player, currentRegion, currentRegion.getId());
            Bukkit.getPluginManager().callEvent(enterRegionEvent);
            cachedRegions.add(currentRegion);
        }
    }

    public void updatePlayerRegions(Player player, PlayerMoveEvent moveEvent) {
        Location loc = player.getLocation();
        Set<ProtectedRegion> currentRegions = new HashSet<>(Objects.requireNonNull(this.plugin.getWorldGuardUtils().getRegionSet(loc)).getRegions());
        Set<ProtectedRegion> cachedRegions = playerRegions.computeIfAbsent(player.getUniqueId(), k -> new HashSet());
        Iterator<ProtectedRegion> cachedIt = cachedRegions.iterator();
        while (cachedIt.hasNext()) {
            ProtectedRegion cachedRegion = cachedIt.next();
            if (!currentRegions.remove(cachedRegion)) {
                cachedIt.remove();
                LeaveRegionEvent leaveRegionEvent = new LeaveRegionEvent(player, cachedRegion, cachedRegion.getId());
                Bukkit.getPluginManager().callEvent(leaveRegionEvent);
            }
        }
        for (ProtectedRegion currentRegion : currentRegions) {
            EnterRegionEvent enterRegionEvent = new EnterRegionEvent(player, currentRegion, currentRegion.getId());
            Bukkit.getPluginManager().callEvent(enterRegionEvent);
            cachedRegions.add(currentRegion);
        }
        Bukkit.getScheduler().runTask(this.plugin, () -> Bukkit.getPluginManager().callEvent(new OptimizedMoveEvent(player, moveEvent, currentRegions, moveEvent.getFrom(), moveEvent.getTo())));
    }

    public void wipePlayerRegions(Player player) {
        if (!playerRegions.containsKey(player.getUniqueId()))
            return;
        for (ProtectedRegion region : playerRegions.get(player.getUniqueId())) {
            LeaveRegionEvent event = new LeaveRegionEvent(player, region, region.getId());
            Bukkit.getPluginManager().callEvent(event);
        }
        playerRegions.remove(player.getUniqueId());
    }
}


