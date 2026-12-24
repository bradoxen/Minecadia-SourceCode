package org.infusedpvp.factionextras.feature.ftop.listener;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.event.*;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;
import org.infusedpvp.factionextras.feature.ftop.api.DefaultSpawnerProvider;
import org.infusedpvp.factionextras.feature.ftop.struct.ClaimChangeAction;
import org.infusedpvp.factionextras.feature.ftop.struct.ClaimChangeType;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.factionextras.feature.spawnerstacking.event.StackedSpawnerAddEvent;
import org.infusedpvp.factionextras.feature.spawnerstacking.event.StackedSpawnerCreateEvent;
import org.infusedpvp.factionextras.feature.spawnerstacking.event.StackedSpawnerRemoveEvent;
import org.infusedpvp.features.FeatureManager;

public class FTopListener implements Listener {

    private final FTopFeature feature;

    public FTopListener(FTopFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void onLandClaim(LandClaimEvent event) {
        if (event.getFaction().isSystemFaction())
            return;

        if (!feature.getManager().isRegistered(event.getFaction().getTag()))
            feature.getManager().registerFaction(event.getFaction().getTag());
        synchronized (feature.getManager().getNeededIterations()) {
            feature.getManager().getNeededIterations().add(new ClaimChangeAction(event.getLocation().getWorld().getName(), new Integer[]{event.getLocation().getChunk().getX(), event.getLocation().getChunk().getZ()}, ClaimChangeType.CLAIM, event.getFaction().getTag()));
        }
    }

    @EventHandler
    public void onCommandPreProcess(PlayerCommandPreprocessEvent event) {
        if (event.getMessage().contains("/f top")) {
            event.setMessage("/ftop");
        }
    }

    @EventHandler
    public void onDisband(FactionDisbandEvent event) {
        if (event.getFaction().isSystemFaction())
            return;
        feature.getManager().deregisterFaction(event.getFaction().getTag());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCreate(FactionCreateEvent event) {
        (new BukkitRunnable() {
            public void run() {
                feature.getManager().registerFaction(event.getFactionTag());
            }
        }).runTaskLater(FactionExtras.getInstance(), 2L);
    }

    @EventHandler
    public void onUnclaim(LandUnclaimEvent event) {
        if (event.getFaction().isSystemFaction())
            return;
        if (!feature.getManager().isRegistered(event.getFaction().getTag()))
            feature.getManager().registerFaction(event.getFaction().getTag());
        synchronized (feature.getManager().getNeededIterations()) {
            feature.getManager().getNeededIterations().add(new ClaimChangeAction(event.getLocation().getWorld().getName(), new Integer[]{event.getLocation().getChunk().getX(), event.getLocation().getChunk().getZ()}, ClaimChangeType.CLAIM, event.getFaction().getTag()));
        }
    }

    @EventHandler
    public void onUnclaimAll(LandUnclaimAllEvent event) {
        if (event.getFaction().isSystemFaction())
            return;
        if (!feature.getManager().isRegistered(event.getFaction().getTag()))
            feature.getManager().registerFaction(event.getFaction().getTag());
        feature.getManager().getTopFactionsMap().replace(event.getFaction().getTag(), feature.getManager().formFactionData());
        feature.getManager().getDisplayFactionsMap().replace(event.getFaction().getTag(), feature.getManager().formFactionData());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockPlace(BlockPlaceEvent e) {
        if (feature.getManager().getStackedSpawnerProvider() == null)
            return;
        if (e.isCancelled())
            return;
        if (Board.getInstance().getFactionAt(new FLocation(e.getBlockPlaced())).isSystemFaction())
            return;
        Player player = e.getPlayer();
        if (!LocUtil.canBreak(e.getPlayer(), e.getBlockPlaced().getLocation()))
            return;
        if (!FeatureManager.getInstance().getByClass(SpawnerStackingFeature.class).getManager().validateSpawner(e.getBlockPlaced()))
            return;
        EntityType typePlaced = feature.getManager().getTypeFromStack(player.getItemInHand());
        if (!feature.getManager().getValues().containsKey(typePlaced))
            return;
        feature.getManager().add(Board.getInstance().getIdAt(new FLocation(e.getBlockPlaced().getLocation())), typePlaced, 1, e.getBlockPlaced().getLocation(), 1);
    }

    @EventHandler
    public void onSSPlace(StackedSpawnerAddEvent e) {
        if (e.isCancelled())
            return;
        if (Board.getInstance().getFactionAt(new FLocation(e.getStackedSpawner().getLocation())).isSystemFaction())
            return;
        EntityType typePlaced = e.getStackedSpawner().getSpawnedType();
        if (!feature.getManager().getValues().containsKey(typePlaced))
            return;
        feature.getManager().add(Board.getInstance().getIdAt(new FLocation(e.getStackedSpawner().getLocation())), typePlaced, e.getAmountToAdd(), e.getStackedSpawner().getLocation(), e.getStackedSpawner().getStackSize());
    }

    @EventHandler
    public void onSSPlace(StackedSpawnerCreateEvent e) {
        if (Board.getInstance().getFactionAt(new FLocation(e.getBlock().getLocation())).isSystemFaction())
            return;
        EntityType typePlaced = e.getEntityType();
        if (!feature.getManager().getValues().containsKey(typePlaced))
            return;
        feature.getManager().add(Board.getInstance().getIdAt(new FLocation(e.getBlock().getLocation())), typePlaced, 1, e.getBlock().getLocation(), 1);
    }

    @EventHandler
    public void onSSPlace(StackedSpawnerRemoveEvent e) {
        if (e.isCancelled())
            return;
        if (Board.getInstance().getFactionAt(new FLocation(e.getStackedSpawner().getLocation())).isSystemFaction())
            return;
        EntityType typePlaced = e.getStackedSpawner().getSpawnedType();
        if (!feature.getManager().getValues().containsKey(typePlaced))
            return;
        feature.getManager().remove(Board.getInstance().getIdAt(new FLocation(e.getStackedSpawner().getLocation())), typePlaced, e.getAmountToRemove(), e.getStackedSpawner().getLocation(), e.getStackedSpawner().getStackSize());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onExplode(EntityExplodeEvent e) {
        if (!(feature.getManager().getStackedSpawnerProvider() instanceof DefaultSpawnerProvider))
            return;
        if (e.isCancelled())
            return;
        for (Block block : e.blockList()) {
            if (Board.getInstance().getFactionAt(new FLocation(e.getLocation().getBlock())).isSystemFaction())
                return;
            if (block.getType() != Material.MOB_SPAWNER)
                continue;
            CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();
            if (!feature.getManager().getValues().containsKey(creatureSpawner.getSpawnedType()))
                return;
            feature.getManager().remove(Board.getInstance().getIdAt(new FLocation(block.getLocation())), creatureSpawner.getSpawnedType(), 1, block.getLocation(), 1);
        }
    }
}
