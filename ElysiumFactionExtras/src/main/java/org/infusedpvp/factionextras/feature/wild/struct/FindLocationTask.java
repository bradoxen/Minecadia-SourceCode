package org.infusedpvp.factionextras.feature.wild.struct;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.wild.WildFeature;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.wild.WildFeature;

import java.util.Random;
import java.util.UUID;

public class FindLocationTask extends BukkitRunnable implements Listener {
    private static final Random random = new Random();
    private final WorldData worldData;
    private final int maxIterations;
    private final Player player;
    private final WildFeature factionsWild;
    private final UUID playerUUID;
    boolean found;
    private int currentIterations;
    private long warmup;

    public FindLocationTask(WildFeature factionsWild, WorldData worldData, int maxIterations, Player player, long warmup) {
        this.found = false;
        this.worldData = worldData;
        this.maxIterations = maxIterations;
        this.currentIterations = 0;
        this.player = player;
        this.factionsWild = factionsWild;
        this.playerUUID = player.getUniqueId();
        this.warmup = warmup * 10L;


        Bukkit.getServer().getPluginManager().registerEvents(this, FactionExtras.getInstance());
        runTaskTimer(FactionExtras.getInstance(), 0L, 2L);
    }

    public void run() {
        if (this.warmup > 0L) {
            if (this.warmup % 10L == 0L) {
                player.sendMessage(factionsWild.prefix("/wild will execute in &f" + (this.warmup / 10) + " &7seconds."));
            }
            this.warmup--;
            return;
        }

        if (!this.found) {
            player.sendMessage(factionsWild.prefix("Attempting to find a suitable location..."));
            this.found = true;
        }

        this.currentIterations++;
        if (this.currentIterations >= this.maxIterations) {
            player.sendMessage(factionsWild.prefix("&cUnable to find a suitable location."));
            cancel();
            finish();
            return;
        }

        int x = getRandomCoordinate();
        int y = 255;
        int z = getRandomCoordinate();
        Location loc = new Location(this.worldData.getWorld(), x, y, z);

        if (!Board.getInstance().getFactionAt(new FLocation(loc)).isWilderness())
            return;

        int cx = loc.getChunk().getX();
        int cz = loc.getChunk().getZ();

        for (int fx = cx - this.worldData.getMinDistanceFromClaims(); fx <= cx + this.worldData.getMinDistanceFromClaims(); fx++) {
            for (int fz = cz - this.worldData.getMinDistanceFromClaims(); fz <= cz + this.worldData.getMinDistanceFromClaims(); fz++) {
                if (!Board.getInstance().getFactionAt(new FLocation(new Location(this.worldData.getWorld(), (fx << 4), 0.0D, (fz << 4)))).isWilderness())
                    return;
            }
        }

        for (; y >= 0; y--) {
            Block blockAt = this.worldData.getWorld().getBlockAt(x, y, z);
            if (blockAt.getType() != Material.AIR) {
                this.player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 100, 49));
                this.player.teleport(blockAt.getLocation().add(0.0D, 2.0D, 0.0D));
                player.sendMessage(factionsWild.prefix("Found a suitable location, teleporting now."));
                HandlerList.unregisterAll(this);
                cancel();
                finish();
                return;
            }
        }
    }

    private int getRandomCoordinate() {
        int min = this.worldData.getMin();
        int max = this.worldData.getMax();
        int range = max - min + 1;
        int sign = (random.nextInt(2) == 1) ? 1 : -1;
        return (random.nextInt(range) + min) * sign;
    }

    public synchronized void cancel() throws IllegalStateException {
        HandlerList.unregisterAll(this);
        super.cancel();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (!event.getPlayer().getUniqueId().equals(this.player.getUniqueId()))
            return;
        cancel();
        finish();
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (this.warmup <= 0L)
            return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ()) {
            if (!event.getPlayer().getUniqueId().equals(this.player.getUniqueId()))
                return;

            double distance = from.distance(to);
            if (distance > 2.0) {
                player.sendMessage(factionsWild.prefix("&cWarmup cancelled due to movement."));
                cancel();
                finish();
            }
        }
    }

    private void finish() {
        this.factionsWild.getManager().finish(this.playerUUID);
    }
}
