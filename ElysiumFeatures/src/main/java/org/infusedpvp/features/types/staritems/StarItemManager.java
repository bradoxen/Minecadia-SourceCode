package org.infusedpvp.features.types.staritems;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.data.StarItem;
import org.infusedpvp.features.types.staritems.data.impl.HybridShardStarItem;
import org.infusedpvp.features.types.staritems.data.impl.SuperiorProtectionUpgrade;
import org.infusedpvp.features.types.staritems.data.impl.SuperiorSharpnessUpgrade;
import org.infusedpvp.features.types.staritems.data.impl.boot.IceSkatesStarItem;
import org.infusedpvp.features.types.staritems.data.impl.boot.SpringsStarItem;
import org.infusedpvp.features.types.staritems.data.impl.chestplate.BandageStarItem;
import org.infusedpvp.features.types.staritems.data.impl.chestplate.FlameCloakStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.BlindfoldStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.ChromaStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.ColossalGooStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.FlamingHallowStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.FounderStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.FrostbiteStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.KingsCrownStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.NitroStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.SantasBeardStarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.TravelerGogglesStarItem;
import org.infusedpvp.features.types.staritems.data.impl.leggings.DiddysOilStarItem;
import org.infusedpvp.features.types.staritems.data.impl.weapon.*;
import org.infusedpvp.features.types.staritems.task.StarItemRefreshTask;

public class StarItemManager {
    private final StarItemFeature feature;

    private final Set<StarItem> currentItems;

    private final ConcurrentHashMap<UUID, List<StarItem>> appliedStarItemsByUUID;

    public StarItemFeature getFeature() {
        return this.feature;
    }

    public Set<StarItem> getCurrentItems() {
        return this.currentItems;
    }

    public ConcurrentHashMap<UUID, List<StarItem>> getAppliedStarItemsByUUID() {
        return this.appliedStarItemsByUUID;
    }

    public StarItemManager(StarItemFeature feature) {
        this.feature = feature;
        this.currentItems = new HashSet<>();
        this.appliedStarItemsByUUID = new ConcurrentHashMap<>();
//        new StarItemRefreshTask(this, feature).runTaskTimerAsynchronously(feature.getMain(), 0L, 100L);
    }

    public void setup() {
        registerStarItem(new FlamingHallowStarItem());
        registerStarItem(new HybridShardStarItem());
        registerStarItem(new SuperiorProtectionUpgrade());
        registerStarItem(new SoulOpenerStarItem());
        registerStarItem(new FrostbiteStarItem());
        registerStarItem(new ChromaStarItem());
        registerStarItem(new NeedleStarItem());
        registerStarItem(new BlindfoldStarItem());
        registerStarItem(new BandageStarItem());
        registerStarItem(new BoomerangStarItem());
        registerStarItem(new ColossalGooStarItem());
        registerStarItem(new NitroStarItem());
        registerStarItem(new SantasBeardStarItem());
        registerStarItem(new IceSkatesStarItem());
        registerStarItem(new KingsCrownStarItem());
        registerStarItem(new FlameCloakStarItem());
        registerStarItem(new SuperiorSharpnessUpgrade());
        registerStarItem(new SoulReaperStarItem());
        registerStarItem(new TravelerGogglesStarItem());
        registerStarItem(new SpringsStarItem());
        registerStarItem(new DiddysOilStarItem());
        registerStarItem(new FounderStarItem(this));
        registerStarItem(new FounderCrystalStarItem(this));
    }

    public void registerStarItem(StarItem item) {
        this.currentItems.add(item);
        if (item instanceof Listener)
            FeaturesPlugin.getInstance().getServer().getPluginManager().registerEvents((Listener) item, FeaturesPlugin.getInstance());
    }

    public StarItem getByName(String name) {
        return this.currentItems.stream()
                .filter(starItem -> starItem.getName().equals(name))
                .findFirst().orElse(null);
    }

    public StarItem getByItem(ItemStack item) {
        return getByName(new NBTItem(item).getString("starItem"));
    }

    public List<StarItem> getStarItemsOnPlayer(Player player) {
        return this.appliedStarItemsByUUID.get(player.getUniqueId());
    }

    public StarItem getStarItemEquippedToItemStack(ItemStack item) {
        if (item == null || item.getType() == Material.AIR)
            return null;
        NBTItem nbtItem = new NBTItem(item);
        if (!nbtItem.hasKey("starType"))
            return null;
        return getByName(nbtItem.getString("starType"));
    }

    public boolean canNotApplyToItem(ItemStack item) {
        return new NBTItem(item).hasKey("starType");
    }

    public boolean isStarItem(ItemStack item) {
        if (item.getType() == Material.AIR)
            return false;
        
        NBTItem nbtItem = new NBTItem(item);
        return nbtItem.hasKey("starItem");
    }

    public Material getForWeapon(Material type, StarItem item) {
        if (type == null || item == null)
            return null;
        if (!type.name().endsWith("_SWORD") && !type.name().endsWith("_AXE") && !type.name().endsWith("HOE"))
            return null;
        String[] parts = type.name().split("_");
        if (parts.length < 2)
            return null;
        String weaponType = parts[parts.length - 1];
        String materialName = (item.getAttatched() + "_" + weaponType).toUpperCase();
        try {
            return Material.valueOf(materialName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}


