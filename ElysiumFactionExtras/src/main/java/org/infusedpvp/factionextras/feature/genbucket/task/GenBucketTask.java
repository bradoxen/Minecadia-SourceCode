package org.infusedpvp.factionextras.feature.genbucket.task;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayers;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.genbucket.struct.GenBucketDirection;
import org.infusedpvp.factionextras.feature.genbucket.struct.GenbucketType;
import org.infusedpvp.features.Feature;

import java.util.ArrayList;
import java.util.List;

public class GenBucketTask extends BukkitRunnable {

    private final List<Block> blocks;
    private final Player player;
    private final Location placedLoc;
    private final GenbucketType type;
    private final GenBucketDirection direction;
    private final Block theWoolBlock;
    int maxX;
    int maxZ;
    int minX;
    int minZ;

    public GenBucketTask(Player player, Location placedLoc, GenbucketType type, GenBucketDirection direction) {
        this.player = player;
        this.placedLoc = placedLoc;
        this.type = type;
        this.direction = direction;
        blocks = new ArrayList<>();
        initiate();
        theWoolBlock = placedLoc.getBlock();
        theWoolBlock.setType(Material.WOOL);
        theWoolBlock.setData((byte) 4);
        theWoolBlock.setMetadata("genBlock", new FixedMetadataValue(FactionExtras.getInstance(), this));
        blocks.add(theWoolBlock);
    }

    @Override
    public void run() {
        Location newer = direction.setupNext(placedLoc);
        if (Board.getInstance().getFactionAt(new FLocation(newer)) != FPlayers.getInstance().getByPlayer(player).getFaction()) {
            cancel();
            return;
        }
        switch (direction) {
            case H_E:
                if (newer.getX() >= maxX) {
                    cancel();
                    return;
                }
                break;
            case H_W:
                if (newer.getX() < minX) {
                    cancel();
                    return;
                }
                break;
            case H_S:
                if (newer.getZ() >= maxZ) {
                    cancel();
                    return;
                }
                break;
            case H_N:
                if (newer.getZ() < minZ) {
                    cancel();
                    return;
                }
                break;
            case V_U:
                if (newer.getY() > 255) {
                    cancel();
                    return;
                }
                break;
            case V_D:
                if (newer.getY() < 1) {
                    cancel();
                    return;
                }
                break;
        }
        Block b = newer.getBlock();

        if (b.getType() == Material.AIR) {
            b.setType(type.getMaterial());
            blocks.add(b);
        } else {
            cancel();
            return;
        }
    }

    private void initiate() {
        if (!placedLoc.getChunk().isLoaded())
            placedLoc.getChunk().load();
        maxX = (placedLoc.getChunk().getX() * 16) + 48;
        maxZ = (placedLoc.getChunk().getZ() * 16) + 64;
        minX = (placedLoc.getChunk().getX() * 16) - 48;
        minZ = (placedLoc.getChunk().getZ() * 16) - 64;
    }

    @Override
    public synchronized void cancel() throws IllegalStateException {
        super.cancel();
        theWoolBlock.setType(type.getMaterial());
        theWoolBlock.removeMetadata("genBlock", FactionExtras.getInstance());
    }

    public void cancelGen(Player player, Feature feature) {
        cancel();
        for (Block block : blocks) {
            block.setType(Material.AIR);
        }
        player.sendMessage(feature.prefix("Reverting &f{0}&7 genned blocks!", blocks.size()));
    }
}
