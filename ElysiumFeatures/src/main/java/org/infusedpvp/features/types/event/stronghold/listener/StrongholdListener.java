package org.infusedpvp.features.types.event.stronghold.listener;

import com.google.common.collect.ImmutableList;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.event.FPlayerLeaveEvent;
import com.massivecraft.factions.event.FactionDisbandEvent;

import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;
import org.infusedpvp.features.types.event.stronghold.data.StrongholdBlock;
import org.infusedpvp.features.types.event.stronghold.manager.StrongholdManager;

public class StrongholdListener implements Listener {
    private final StrongholdFeature strongholdSystem;

    private final List<Material> allowedTypes = ImmutableList.of(Material.GLASS, Material.STAINED_GLASS, Material.WOOL);

    public StrongholdListener(StrongholdFeature strongholdSystem) {
        this.strongholdSystem = strongholdSystem;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event) {
        Stronghold stronghold = this.strongholdSystem.getManager().getStrongholdBlocks(event.getBlock().getLocation());
        if (stronghold == null)
            return;
        StrongholdBlock blockData = stronghold.getStrongholdBlockMap().computeIfAbsent(event.getBlock().getLocation(), block -> new StrongholdBlock(event.getBlock().getLocation()));
        blockData.handleBreak(event.getPlayer());
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        Stronghold stronghold = this.strongholdSystem.getManager().getStrongholdBlocks(event.getBlock().getLocation());
        if (stronghold == null)
            return;
        if (!this.strongholdSystem.getManager().isControlling(event.getPlayer(), stronghold.getInternal())) {
            event.getPlayer().sendMessage(this.strongholdSystem.prefix("&cYou may not place blocks in a stronghold you don't control."));
            event.setCancelled(true);
            return;
        }
        Material blockType = event.getBlockPlaced().getType();
        if (!this.allowedTypes.contains(blockType)) {
            event.getPlayer().sendMessage(this.strongholdSystem.prefix("&cThis block type is not allowed to be placed."));
            event.setCancelled(true);
            return;
        }
        event.setBuild(true);
        stronghold.getPlacedBlockSet().add(event.getBlock().getLocation());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBucket(PlayerBucketEmptyEvent event) {
        Stronghold stronghold = this.strongholdSystem.getManager().getStrongholdWarZone(event.getBlockClicked().getLocation());
        if (stronghold != null) {
            event.getPlayer().sendMessage(this.strongholdSystem.prefix("&cYou are not allowed to bucket in a Stronghold."));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onFly(PlayerToggleFlightEvent event) {
        if (event.getPlayer().isOp())
            return;
        Stronghold stronghold = this.strongholdSystem.getManager().getStrongholdWarZone(event.getPlayer().getLocation());
        if (stronghold != null) {
            event.getPlayer().sendMessage(this.strongholdSystem.prefix("&cDue to entering a Stronghold, your flight has been disabled."));
            event.getPlayer().setFlying(false);
            event.getPlayer().setAllowFlight(false);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();
        if (to.getBlock().equals(from.getBlock()))
            return;
        Player player = event.getPlayer();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (!fPlayer.hasFaction())
            return;
        StrongholdManager manager = this.strongholdSystem.getManager();
        Stronghold strongholdTo = manager.getStronghold(to);
        Stronghold strongholdFrom = manager.getStronghold(from);
        if (strongholdFrom != null && strongholdFrom != strongholdTo && strongholdFrom.getPlayers().remove(fPlayer)) {
            strongholdFrom.updateAttackers();
            return;
        }
        Faction faction = fPlayer.getFaction();
        if (manager.getControllingStronghold(faction) != null)
            return;
        if (strongholdTo != null && strongholdTo.getPlayers().add(fPlayer))
            strongholdTo.updateAttackers();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onTeleport(PlayerTeleportEvent event) {
        Stronghold strongholdTo = this.strongholdSystem.getManager().getStronghold(event.getTo());
        Stronghold strongholdFrom = this.strongholdSystem.getManager().getStronghold(event.getFrom());
        if (strongholdFrom == null || strongholdFrom == strongholdTo)
            return;
        Player player = event.getPlayer();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (strongholdFrom.getPlayers().add(fPlayer))
            strongholdFrom.updateAttackers();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Stronghold stronghold = this.strongholdSystem.getManager().getStronghold(player.getLocation());
        if (stronghold == null)
            return;
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (stronghold.getPlayers().remove(fPlayer))
            stronghold.updateAttackers();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        Stronghold stronghold = this.strongholdSystem.getManager().getStronghold(player.getLocation());
        if (stronghold == null)
            return;
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (stronghold.getPlayers().remove(fPlayer))
            stronghold.updateAttackers();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onFPlayerLeave(FPlayerLeaveEvent event) {
        FPlayer fPlayer = event.getfPlayer();
        if (fPlayer == null)
            return;
        Player player = Bukkit.getPlayer(UUID.fromString(fPlayer.getId()));
        if (player == null || !player.isOnline())
            return;
        Stronghold stronghold = this.strongholdSystem.getManager().getStronghold(player.getLocation());
        if (stronghold == null)
            return;
        if (stronghold.getPlayers().remove(fPlayer))
            stronghold.updateAttackers();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDisband(FactionDisbandEvent event) {
        Faction faction = event.getFaction();
        if (this.strongholdSystem.getManager().getControllingStronghold(faction) == null)
            return;
        if (event.getPlayer() != null)
            event.getPlayer().sendMessage(this.strongholdSystem.prefix("&cYou cannot disband your faction while you are in control of a Stronghold."));
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageWithStronghold(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            Player player = (Player) event.getDamager();
            if (!this.strongholdSystem.getManager().isControlling(player, "Infernal"))
                return;
            if (event.getEntity().hasMetadata("no_stronghold_effects"))
                return;
            event.setDamage(event.getDamage() * 1.1D);
        }
        if (event.getEntity() instanceof Player) {
            Player target = (Player) event.getEntity();
            if (!this.strongholdSystem.getManager().isControlling(target, "Frozen"))
                return;
            event.setDamage(event.getDamage() * 0.9D);
        }
    }

    @EventHandler
    public void onJoinStronghold(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Location location = player.getLocation();
        Stronghold stronghold = this.strongholdSystem.getManager().getStrongholdWarZone(location);
        if (stronghold == null)
            return;
        player.teleport(Bukkit.getWorld("world").getSpawnLocation());
        player.sendMessage(this.strongholdSystem.prefix("&cYou were teleported back to spawn because you cannot log out in a Stronghold."));
    }
}


