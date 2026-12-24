package org.infusedpvp.factionextras.feature.chunkloader.manager;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import lombok.Getter;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.factionextras.feature.chunkloader.ChunkLoaderFeature;
import org.infusedpvp.factionextras.feature.chunkloader.struct.Chunkloader;
import org.infusedpvp.factionextras.feature.chunkloader.ChunkLoaderFeature;
import org.infusedpvp.factionextras.feature.chunkloader.struct.Chunkloader;

import java.util.HashMap;
import java.util.UUID;

@Getter
public class ChunkLoaderManager {

    private final ChunkLoaderFeature feature;
    private final HashMap<Chunkloader, Chunk> placedLoaders;

    public ChunkLoaderManager(ChunkLoaderFeature feature) {
        this.feature = feature;
        placedLoaders = new HashMap<>();
    }

    public Chunkloader getChunkloaderByUUID(UUID uuid) {
        return placedLoaders.keySet().stream().filter(chunkloader -> chunkloader.getUuid() == uuid).findFirst().orElse(null);
    }

    public Chunkloader getByLocation(Location location) {
        return placedLoaders.keySet().stream().filter(chunkloader -> chunkloader.getLocation().getBlockX() == location.getBlockX() && chunkloader.getLocation().getBlockY() == location.getBlockY() && chunkloader.getLocation().getBlockZ() == location.getBlockZ()).findFirst().orElse(null);
    }

    public Chunkloader getFromChunk(Chunk chunk) {
        return placedLoaders.keySet().stream().filter(chunkloader -> chunkloader.getChunk() == chunk).findFirst().orElse(null);
    }

    public boolean hasChunkLoader(Chunk chunk) {
        return placedLoaders.values().stream().anyMatch(chunk1 -> chunk1 == chunk);
    }

    public ItemStack buildChunkLoader() {
        ItemBuilder builder = new ItemBuilder(Material.BEACON);
        builder.name("&8» &b&lChunk Loader &8«");
        builder.lore("");
        builder.lore("&7Place this beacon inside of any");
        builder.lore("&7of your faction's claims to have");
        builder.lore("&7the chunk loaded at all times.");
        builder.lore("");
        NBTItem nbtItem = new NBTItem(builder);
        nbtItem.setBoolean("chunkloader", true);
        return nbtItem.getItem();
    }

    public boolean isChunkLoader(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() != Material.BEACON) {
            return false;
        }
        NBTItem item = new NBTItem(itemStack);
        return item.hasKey("chunkloader");
    }
}
