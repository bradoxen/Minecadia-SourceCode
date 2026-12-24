package org.infusedpvp.features.types.balloons.struct;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;

@Getter
public class BalloonManager {
    private final BalloonFeature feature;

    private final Map<UUID, Balloon> activeBalloons;

    private final List<Balloon> registeredBalloons;

    public BalloonManager(BalloonFeature feature) {
        this.feature = feature;
        this.activeBalloons = new ConcurrentHashMap<>();
        this.registeredBalloons = new ArrayList<>();
        new BalloonRefreshTask(this).runTaskTimerAsynchronously(feature.getMain(), 0L, 100L);
    }

    public Balloon getByName(String name) {
        return this.registeredBalloons.stream().filter(balloon -> balloon.getName().equals(name)).findFirst().orElse(null);
    }

    public Balloon getByItem(ItemStack item) {
        return getByName(new NBTItem(item).getString("balloonItem"));
    }

    public Balloon getBalloonEquipped(ItemStack item) {
        if (item == null || item.getType() == Material.AIR)
            return null;

        NBTItem item1 = new NBTItem(item);
        if (!item1.hasKey("balloonType"))
            return null;

        return getByName(item1.getString("balloonType"));
    }

    public boolean canNotApplyToItem(ItemStack item) {
        NBTItem nbtItem = new NBTItem(item);
        return nbtItem.hasKey("balloonType");
    }

    public boolean isBalloonItem(ItemStack item) {
        if (item.getType() == Material.AIR)
            return false;

        NBTItem nbtItem = new NBTItem(item);
        return nbtItem.hasKey("balloonItem");
    }

    public Balloon fetch(Player player) {
        return this.activeBalloons.getOrDefault(player.getUniqueId(), null);
    }

    public void remove(Player player) {
        Balloon balloon = fetch(player);
        if (balloon == null)
            return;

        balloon.killVisual(player);
        this.activeBalloons.remove(player.getUniqueId());
    }

    public void update(Player player, Balloon balloon) {
        this.activeBalloons.put(player.getUniqueId(), balloon);
    }

    public void registerBalloon(Balloon balloon) {
        this.registeredBalloons.add(balloon);

        if (balloon instanceof Listener)
            Bukkit.getPluginManager().registerEvents((Listener) balloon, FeaturesPlugin.getInstance());
    }

    public void handleBalloonEquip(Player player, Balloon balloon) {
        player.sendMessage(this.feature.prefix("&7You have equipped a {0}&7!", balloon.getDisplayName()));

        balloon.applyEquipEffect(player);
        balloon.killVisual(player);
        balloon.spawnVisual(player);

        this.feature.getManager().update(player, balloon);
    }

    public void handleBalloonUnEquip(Player player, Balloon balloon) {
        balloon.killVisual(player);
        player.sendMessage(this.feature.prefix("&7You have un-equipped a {0}&7!", balloon.getDisplayName()));

        balloon.applyUnequipEffect(player);
        this.feature.getManager().remove(player);
    }
}


