package org.infusedpvp.factionextras.feature.chunkbuster;

import com.sk89q.worldguard.util.collect.LongHash;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.factionextras.FactionExtras;

public class ChunkBusterListener implements Listener {

    private final ChunkBusterFeature chunkBusterFeature;

    public ChunkBusterListener(ChunkBusterFeature chunkBusterFeature) {
        this.chunkBusterFeature = chunkBusterFeature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPlace(BlockPlaceEvent event) {
        if(event.getBlockPlaced().getType() != Material.BEACON)
            return;

        Player player = event.getPlayer();
        ItemStack itemStack = player.getItemInHand();
        if(itemStack == null || !chunkBusterFeature.isChunkBuster(itemStack))
            return;

        event.setCancelled(true);

        Location center = event.getBlockPlaced().getLocation();
        if(!LocUtil.canBreak(player, center) || LocUtil.isOutsideOfBorder(player, center)) {
            player.sendMessage(chunkBusterFeature.prefix("&cYou cannot place that ChunkBuster here."));
            return;
        }

        Cooldown cooldown = chunkBusterFeature.getCooldown(player);
        if(cooldown != null && !cooldown.isOver()) {
            player.sendMessage(chunkBusterFeature.prefix("&cYou cannot place another ChunkBuster for {0}.", cooldown.getFormattedTime()));
            return;
        }

        long hash = LongHash.toLong(center.getChunk().getX(), center.getChunk().getZ());
        if(chunkBusterFeature.getCurrentBusts().contains(hash)) {
            player.sendMessage(chunkBusterFeature.prefix("&cThere is already an active buster in this chunk."));
            return;
        }

        if(!player.isOp() || player.getGameMode() != GameMode.CREATIVE) {
            if(itemStack.getAmount() > 1) {
                itemStack.setAmount(itemStack.getAmount() - 1);
                player.setItemInHand(itemStack);
            } else
                player.setItemInHand(null);
            player.updateInventory();
        }

        chunkBusterFeature.addCooldown(player);
        chunkBusterFeature.getCurrentBusts().add(hash);

        RunnableBuilder.bind(() -> {
            center.getBlock().setData((byte) 0);
            center.getBlock().setType(Material.AIR);

            ChunkBusterTask task = new ChunkBusterTask(player, center, chunkBusterFeature);
            task.runTaskLater(FactionExtras.getInstance(), 20L * 3L);

            player.sendMessage(chunkBusterFeature.prefix("Your ChunkBuster task is now starting. You have &c3&7 seconds to be safe from the chunk bust."));
        }).runSync();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        if(chunkBusterFeature.getCurrentBusts().contains(LongHash.toLong(chunk.getX(), chunk.getZ())))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onQuit(PlayerQuitEvent event) {
        chunkBusterFeature.removeCooldown(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onKick(PlayerKickEvent event) {
        chunkBusterFeature.removeCooldown(event.getPlayer());
    }
}
