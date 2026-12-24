package org.infusedpvp.factionextras.feature.chunkbusterold.manager;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.chunkbusterold.ChunkbusterFeature;

import java.util.*;

@Getter
@Setter
public class ChunkbusterManager {

    private ChunkbusterFeature feature;
    private List<Material> blacklistedMaterials;
    private Map<UUID, Cooldown> cooldowns;
    private List<BukkitTask> chunkTasks;
    private BukkitTask task;

    public ChunkbusterManager(ChunkbusterFeature feature) {
        this.feature = feature;
        blacklistedMaterials = Arrays.asList(Material.AIR, Material.CHEST, Material.MOB_SPAWNER, Material.BEACON, Material.BEDROCK);
        cooldowns = new HashMap<>();
        chunkTasks = new ArrayList<>();
    }

    public ItemStack getChunkBuster() {
        ItemBuilder builder = new ItemBuilder(Material.BEACON).name("&8» &c&lChunk Buster &8«").amount(1).lore("", "&7&oPlace me to mine out an entire chunk,", "&7&ofrom bedrock to sky limit.", "");
        NBTItem item = new NBTItem(builder);
        item.setBoolean("chunkbuster", true);
        return item.getItem();
    }

    public void handlePlace(Chunk chunk) {
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();

        chunkTasks.add(task = new BukkitRunnable() {
            int x = chunkX * 16;
            int z = chunkZ * 16;
            List<Location> locations = new ArrayList<>();

            @Override
            public void run() {
                if (locations.isEmpty()) {
                    for (int i = 0; i < 256; i++) {
                        Location blockLoc = new Location(chunk.getWorld(), x, i, z);
                        if (!blacklistedMaterials.contains(blockLoc.getBlock().getType())) {
                            locations.add(blockLoc);
                        }
                    }
                }

                int processed = 0;
                while (processed < 256 && !locations.isEmpty()) {
                    Location blockLoc = locations.remove(0);
                    blockLoc.getBlock().setType(Material.AIR);
                    processed++;
                }

                x++;
                if (x >= chunkX * 16 + 16) {
                    x = chunkX * 16;
                    z++;
                    if (z >= chunkZ * 16 + 16) {
                        chunkTasks.remove(task);
                        cancel();
                    }
                }
            }
        }.runTaskTimer(FactionExtras.getInstance(), 0, 1));
    }

}
