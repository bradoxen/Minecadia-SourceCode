package org.infusedpvp.features.types.staritems.task;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import net.jodah.expiringmap.ExpiringMap;
import org.bukkit.Chunk;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;

public class ColossalRotTask extends BukkitRunnable {
    private final Player user;

    private final ExpiringMap<Vector, BlockData> locations;

    private int time;

    public ColossalRotTask(Player player) {
        this.user = player;

        this.locations = ExpiringMap.builder().expiration(200L, TimeUnit.MILLISECONDS).asyncExpirationListener((key, value) -> {
            Vector vector = (Vector) key;
            BlockData data = (BlockData) value;
            this.user.getWorld().getPlayers().forEach(player1 -> player1.sendBlockChange(vector.toLocation(this.user.getWorld()), data.getType(), data.getData()));
        }).build();
    }

    public void run() {
        if (this.time >= 80) {
            cancel();
            return;
        }

        Chunk chunk = this.user.getLocation().getChunk();
        if (!chunk.isLoaded())
            chunk.load();

        for (Vector vector : getVectors(this.user, 6)) {
            for (Player player : PlayerUtils.getNearbyPlayers(this.user.getLocation(), 32.0D, 32.0D, 32.0D)) {
                player.sendBlockChange(vector.toLocation(this.user.getWorld()), Material.WOOL, DyeColor.LIME.getWoolData());
                if (this.locations.containsKey(vector)) {
                    this.locations.resetExpiration(vector);
                    continue;
                }

                this.locations.put(vector, new BlockData(vector.toLocation(this.user.getWorld()).getBlock().getType(), vector.toLocation(this.user.getWorld()).getBlock().getData()));
            }
        }

        List<Player> players = this.user.getNearbyEntities(6.0D, 6.0D, 6.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> (player != this.user)).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(this.user, player)).filter(player -> !player.hasMetadata("vanish")).collect(Collectors.toList());
        players.forEach(player -> player.damage(10.0D));
        this.time++;
    }

    private Set<Vector> getVectors(Player player, int radius) {
        Location center = player.getLocation().clone();
        Set<Vector> vectors = new HashSet<>();
        int cx = center.getBlockX(), cz = center.getBlockZ();
        
        int radiusSquared = radius * radius;
        for (int x = cx - radius; x <= cx + radius; x++) {
            for (int z = cz - radius; z <= cz + radius; z++) {
                if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared) {
                    Location location = new Location(player.getWorld(), x, 0.0D, z);
                    location.setY(getHighestY(location.getWorld(), x, z, center.getBlockY() + 3));
                    if (isValid(location.getBlock()))
                        vectors.add(location.getBlock().getLocation().toVector());
                }
            }
        }
        return vectors;
    }

    private boolean isValid(Block block) {
        return (block.getType() != Material.AIR && block.getType().isSolid() && !block.getType().name().contains("SLAB") && !block.getType().name().contains("STAIR") && !block.getType().name().contains("SIGN"));
    }

    private int getHighestY(World world, int x, int z, int startingY) {
        int i = startingY;
        while (i > 0) {
            Location location = new Location(world, x, i, z);
            Material material = location.getBlock().getType();
            if (material != Material.AIR && material.isSolid() && !material.name().contains("SIGN"))
                return i;
            i--;
        }
        return i;
    }

    private class BlockData {
        private final Material type;

        private final byte data;

        public Material getType() {
            return this.type;
        }

        public byte getData() {
            return this.data;
        }

        public BlockData(Material type, byte data) {
            this.type = type;
            this.data = data;
        }
    }
}


