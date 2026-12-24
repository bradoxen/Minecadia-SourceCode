package org.infusedpvp.factionextras.feature.chunkbusterold.listener;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.struct.Role;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.factionextras.feature.chunkbusterold.ChunkbusterFeature;
import org.infusedpvp.factionextras.feature.chunkbusterold.menu.ChunkConfirmMenu;

public class ChunkbusterListener implements Listener {

    private final ChunkbusterFeature feature;

    public ChunkbusterListener(ChunkbusterFeature feature) {
        this.feature = feature;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack itemStack = event.getItemInHand();
        if (itemStack.getType() == Material.AIR || !itemStack.hasItemMeta())
            return;
        NBTItem item = new NBTItem(itemStack);
        if (!item.hasKey("chunkbuster"))
            return;

        event.setCancelled(true);

        FPlayer player = FPlayers.getInstance().getByPlayer(event.getPlayer());
        if (!player.hasFaction()) {
            event.getPlayer().sendMessage(feature.prefix("&cYou have to have a faction to use chunkbusters."));
            return;
        }

        if (!player.getRole().isAtLeast(Role.MODERATOR)) {
            event.getPlayer().sendMessage(feature.prefix("&cYou have to be atleast a faction moderator to use chunkbusters."));
            return;
        }

        if (!event.getPlayer().getWorld().getName().equalsIgnoreCase("world")) {
            event.getPlayer().sendMessage(feature.prefix("&cYou can only place chunk busters in the over world."));
            return;
        }

        FLocation location = new FLocation(event.getBlockPlaced().getLocation());

        if (Board.getInstance().getFactionAt(location).isSystemFaction() || Board.getInstance().getFactionAt(location) != player.getFaction()) {
            event.getPlayer().sendMessage(feature.prefix("&cYou can only use a chunkbuster in your own claim."));
            return;
        }

        Cooldown cooldown = feature.getManager().getCooldowns().get(event.getPlayer().getUniqueId());
        if (cooldown != null && !cooldown.isOver()) {
            player.sendMessage(feature.prefix("&cYou are on chunkbuster cooldown for {0}.", cooldown.getFormattedTime()));
            return;
        }
        ChunkConfirmMenu menu = new ChunkConfirmMenu();
        menu.show(player.getPlayer(), event.getBlockPlaced().getChunk());
    }
}
