package org.infusedpvp.factionextras.feature.chunkbuster;

import com.sk89q.worldguard.util.collect.LongHash;
import lombok.Getter;
import net.coreprotect.CoreProtect;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.util.block.BasicMassBlockUpdate;
import org.infusedpvp.features.FeatureManager;

import java.util.EnumSet;
import java.util.Set;

@Getter
public class ChunkBusterTask extends BukkitRunnable {

    private static final Set<Material> IGNORED_TYPES = EnumSet.of(
            Material.BEDROCK, Material.MOB_SPAWNER, Material.CHEST, Material.TRAPPED_CHEST, Material.DISPENSER
    );

    private final Player player;
    private final Chunk chunk;

    private final int bx, bz;
    private final BasicMassBlockUpdate blockUpdate;

    public ChunkBusterTask(Player player, Location center, ChunkBusterFeature chunkBusterFeature) {
        this.player = player;
        this.chunk = center.getChunk();

        this.bx = chunk.getX() << 4;
        this.bz = chunk.getZ() << 4;

        this.blockUpdate = new BasicMassBlockUpdate(Material.AIR, chunk.getWorld(), FactionExtras.getInstance(), 750, () -> {
            chunkBusterFeature.getCurrentBusts().remove(LongHash.toLong(chunk.getX(), chunk.getZ()));

            if(player.isOnline())
                player.sendMessage(chunkBusterFeature.prefix(StringUtil.format("Your ChunkBuster at chunk ({0}, {1}) has been finished.", chunk.getX(), chunk.getZ())));
        });
        this.blockUpdate.addChunk(chunk);
    }

    @Override
    public void run() {
        if(!chunk.isLoaded())
            chunk.load();
        for(int xx = bx; xx < bx + 16; xx++) {
            for(int zz = bz; zz < bz + 16; zz++) {
                for(int y = 1; y < chunk.getWorld().getMaxHeight(); y++) {
                    Block current = chunk.getWorld().getBlockAt(xx, y, zz);
                    if(current == null || IGNORED_TYPES.contains(current.getType()))
                        continue;

                    blockUpdate.addBlock(xx, y, zz);

                    try {
                        CoreProtect.getInstance().getAPI().logRemoval(player.getName() + " (ChunkBuster)", current.getLocation(), current.getType(), current.getData());
                    } catch(Exception ignored) { }
                }
            }
        }

        this.blockUpdate.run();
        cancel();
    }

}
