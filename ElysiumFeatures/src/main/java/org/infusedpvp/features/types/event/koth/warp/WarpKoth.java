package org.infusedpvp.features.types.event.koth.warp;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.iface.RelationParticipator;

import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.koth.KothFeature;
import org.infusedpvp.features.types.event.koth.data.Koth;
import org.infusedpvp.features.types.event.koth.event.KothCaptureEvent;
import org.infusedpvp.features.types.event.koth.event.KothStartEvent;
import org.infusedpvp.lootbags.LootBagPlugin;

public class WarpKoth extends Koth {
    private final String worldName;

    public String getWorldName() {
        return this.worldName;
    }

    public WarpKoth() {
        super("Warp", ChatColor.DARK_AQUA);
        this.worldName = "warp_koth";
        setHologramLocation(new Location(Bukkit.getWorld(this.worldName), 0.5D, 75.0D, 0.5D));
    }

    public void start() {
        KothFeature kothSystem = FeatureManager.getInstance().getByClass(KothFeature.class);

        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(kothSystem.prefix("The {0} KOTH &7has begun! To go there, do /warp koth! Who will conquer the hill and reap the rewards?", getDisplayName(), getHologramLocation().getX(), getHologramLocation().getZ()));
        Bukkit.broadcastMessage(" ");

        setRunning(true);

        KothStartEvent kothStartEvent = new KothStartEvent(this);
        kothStartEvent.call();
    }

    public void end() {
        setRunning(false);

        if (getHologram() != null && !getHologram().isDeleted())
            getHologram().delete();

        KothFeature kothSystem = FeatureManager.getInstance().getByClass(KothFeature.class);
        Faction capper = getCappingFaction();

        if(capper == null)
            return;

        if (getPercentage().get() >= 97.5D && capper != null) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                FPlayer otherFPlayer = FPlayers.getInstance().getByPlayer(other);
                other.sendMessage(" ");
                other.sendMessage(kothSystem.prefix("{0} &7has captured the {1} KOTH&7!", capper.getTag(otherFPlayer), getDisplayName()));
                other.sendMessage(" ");
            }
            RunnableBuilder.bind(() -> {
                int amount = 5;
                InvUtil.addItems(getCapper().getPlayer(), new ItemBuilder(LootBagPlugin.getInstance().getManager().getByName("COMPETITIVE").getLootBag()).amount(amount));
                capper.sendMessage(kothSystem.prefix("&a{0} &7was given the rewards!", getCapper().describeTo(capper)));
            }).runSync();
        }

        KothCaptureEvent event = new KothCaptureEvent(this, capper, getCapper().getPlayer());
        event.call();

        kothSystem.setKoth(null);
        kothSystem.setNextKoth(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(30L));
        if (this.lcWaypoint != null)
            Bukkit.getOnlinePlayers().forEach(player -> LunarClientAPI.getInstance().removeWaypoint(player, this.lcWaypoint));

        getPercentage().set(0.0D);
        WarpKothListener.dataCache.invalidateAll();

        new BukkitRunnable() {
            public void run() {
                Bukkit.getWorld(WarpKoth.this.worldName).getPlayers().forEach(player -> player.teleport(Bukkit.getWorld("world").getSpawnLocation()));
            }
        }.runTask(FeaturesPlugin.getInstance());

        setRunning(false);
    }
}


