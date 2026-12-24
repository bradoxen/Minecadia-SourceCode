package org.infusedpvp.factionextras.feature.chunkloader.listener;

import com.massivecraft.factions.*;
import com.massivecraft.factions.struct.Role;
import net.techcable.tacospigot.event.entity.SpawnerPreSpawnEvent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.SpawnerSpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.chunkloader.ChunkLoaderFeature;
import org.infusedpvp.factionextras.feature.chunkloader.struct.ChunkLoaderType;
import org.infusedpvp.factionextras.feature.chunkloader.struct.Chunkloader;
import org.infusedpvp.modules.utils.FactionUtils;

import java.util.Arrays;
import java.util.List;

public class ChunkLoaderListener implements Listener {

    private final ChunkLoaderFeature feature;

    public ChunkLoaderListener(ChunkLoaderFeature feature) {
        this.feature = feature;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        Chunkloader chunkloader = feature.getManager().getFromChunk(chunk);
        if (chunkloader == null) {
            return;
        }
        if (!chunkloader.isRunning()) {
            return;
        }
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCreatureSpawn(SpawnerPreSpawnEvent event) {
        Chunk chunk = event.getLocation().getChunk();
        if(isPlayerNearby(event.getLocation())) {
            return;
        }
        if(!feature.getManager().hasChunkLoader(chunk)) {
            event.setCancelled(true);
            return;
        }
        Chunkloader chunkloader = feature.getManager().getFromChunk(chunk);
        if(chunkloader == null || !chunkloader.isRunning()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlaceEvent(BlockPlaceEvent event) {
        Block block = event.getBlockPlaced();
        if (block.getType() != Material.BEACON) {
            return;
        }
        ItemStack itemStack = event.getItemInHand();
        if (!feature.getManager().isChunkLoader(itemStack))
            return;
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(event.getPlayer());
        if (!fPlayer.hasFaction()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(feature.prefix("&cYou must be in a faction to use this item."));
            return;
        }
        FLocation location = new FLocation(event.getBlockPlaced());
        if (Board.getInstance().getFactionAt(location).isSystemFaction() || Board.getInstance().getFactionAt(location) != fPlayer.getFaction()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(feature.prefix("&cYou may only place this in your faction's claim."));
            return;
        }
        if (!fPlayer.getRole().isAtLeast(Role.MODERATOR)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(feature.prefix("&cYou must be atleast mod to place this."));
            return;
        }
        if (feature.getManager().hasChunkLoader(event.getBlock().getChunk())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(feature.prefix("&cThis chunk already has a chunk loader placed."));
            return;
        }
        Chunkloader chunkloader = new Chunkloader(event.getBlockPlaced().getLocation(), ChunkLoaderType.NORMAL);
        
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Chunkloader chunkloader = feature.getManager().getByLocation(block.getLocation());
        if (chunkloader == null) {
            return;
        }
        FLocation location = new FLocation(chunkloader.getLocation());
        if(Board.getInstance().getFactionAt(location).isSystemFaction() || Board.getInstance().getFactionAt(location) != FPlayers.getInstance().getByPlayer(event.getPlayer()).getFaction()) {
            event.getPlayer().sendMessage(feature.prefix("&cYou may only break these in your own claim."));
            event.setCancelled(true);
            return;
        }
        chunkloader.remove();
        block.getWorld().dropItemNaturally(block.getLocation(), feature.getManager().buildChunkLoader());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onCropGrowEvent(BlockGrowEvent event) {
        Location location = event.getBlock().getLocation();
        if(isPlayerNearby(location)) {
            return;
        }
        if(!feature.getManager().hasChunkLoader(location.getChunk())) {
            event.setCancelled(true);
            return;
        }
        Chunkloader chunkloader = feature.getManager().getFromChunk(location.getChunk());
        if(chunkloader == null || !chunkloader.isRunning()) {
            event.setCancelled(true);
        }
    }


    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        handleExplosion(event.blockList());
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        handleExplosion(event.blockList());
    }


    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        Chunkloader chunkloader = feature.getManager().getByLocation(block.getLocation());
        if (chunkloader == null) {
            return;
        }
        event.setCancelled(true);

        if (FactionUtils.getFactionAt(block.getLocation()) == FactionUtils.getFaction(event.getPlayer())) {
            showUI(event.getPlayer(), chunkloader);
            return;
        }

        event.getPlayer().sendMessage(StringUtil.color("&cYou don't have permission to edit this chunk loader."));
    }

    private void handleExplosion(List<Block> toDestroy) {
        for (Block block : toDestroy) {
            Chunkloader chunkloader = feature.getManager().getByLocation(block.getLocation());
            if (chunkloader == null) {
                continue;
            }
            feature.getManager().getPlacedLoaders().remove(chunkloader);
            chunkloader.remove();
            block.getWorld().dropItemNaturally(block.getLocation(), feature.getManager().buildChunkLoader());
        }
    }

    private void showUI(Player player, Chunkloader chunkloader) {
        ChestMenu menu = new ChestMenu("Chunk Loader", 3);
        menu.fillSides(Button.PLACEHOLDER);
        menu.setButton(13, new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.LIME.getWoolData()).name("&a&lStart Chunk Loader").lore("&7Click here to start the chunk process", "&7for 24 hours."), (player1, clickInformation) -> {
            PlayerUtils.playSound(player1, Sound.LEVEL_UP, 1.0F);
            chunkloader.activate();
            player1.closeInventory();
            player1.sendMessage(feature.prefix("You have executed the chunk loading process."));
            chunkloader.updateHologram();
        }));
        menu.buildInventory();
        menu.show(player);
    }

    public boolean isPlayerNearby(Location location) {
        for(Entity e : location.getWorld().getNearbyEntities(location, 16, 16, 16)) {
            if(e instanceof Player) {
                return true;
            }
        }
        return false;
    }

}