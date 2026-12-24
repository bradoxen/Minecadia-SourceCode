package org.infusedpvp.features.types.masks.manager;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.features.types.masks.data.AncientMultiMask;
import org.infusedpvp.features.types.masks.data.Mask;
import org.infusedpvp.features.types.masks.data.MultiMask;

public class MaskRegistry {
    private final Map<String, Mask> masks;

    private final Map<UUID, Mask> activeMasks;

    private final Map<Integer, Player> playersById;

    private final MasksFeature feature;

    public Map<String, Mask> getMasks() {
        return this.masks;
    }

    public Map<UUID, Mask> getActiveMasks() {
        return this.activeMasks;
    }

    public Map<Integer, Player> getPlayersById() {
        return this.playersById;
    }

    public MaskRegistry(MasksFeature feature) {
        this.masks = new HashMap<>();
        this.playersById = new HashMap<>();
        this.activeMasks = new ConcurrentHashMap<>();
        this.feature = feature;
    }

    public void registerMask(Mask mask) {
        this.masks.put(mask.name.toLowerCase(), mask);
        if (mask instanceof Listener)
            FeaturesPlugin.getInstance().getServer().getPluginManager().registerEvents((Listener) mask, FeaturesPlugin.getInstance());
    }

    public boolean isMask(ItemStack itemStack) {
        return (itemStack.getType() == Material.SKULL_ITEM && itemStack.hasItemMeta() && new NBTItem(itemStack).hasKey("masks"));
    }

    public Mask getMask(ItemStack itemStack) {
        String maskName = new NBTItem(itemStack).getString("masks");
        return getMask(maskName);
    }

    public Mask getAttached(ItemStack itemStack) {
        String attached = new NBTItem(itemStack).getString("attachedMask");
        if (attached == null)
            return null;
        return getMask(attached);
    }

    private Mask getMask(String string) {
        if (!string.startsWith("multi:") && !string.startsWith("ancientmulti:"))
            return getByName(string);
        Set<Mask> masks = Stream.of(string.split(":")[1].split(","))
                .map(this.masks::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (masks.isEmpty())
            return string.startsWith("ancientmulti:") ? new AncientMultiMask() : new MultiMask();
        return string.startsWith("ancientmulti:") ? new AncientMultiMask(masks) : new MultiMask(masks);
    }

    public Mask getRandomMask() {
        List<Mask> masks = new ArrayList<>(this.masks.values());
        masks.removeIf(mask -> (mask instanceof org.infusedpvp.features.types.masks.type.FounderMask || mask instanceof org.infusedpvp.features.types.masks.type.CorruptorMask));
        return masks.get(RandomUtil.getRandInt(0, masks.size() - 1));
    }

    public ItemStack getRandomMaskItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNmYwMDk5MWFlNzljYWMzNGUzNTgzNTdjMTNkYjY5Y2E2ZmVkODJiOGE1OWE5MjE4OWYzZmU0ZmRiMmU0ZTU4OSJ9fX0=").name("&6&lRandom Mask").lore("", "&fFeelin lucky? With this mystery", "&fskull, you could get any masks.", "", "&7Left click to view all", "&7available masks.", "&7Right click to receive", "&7a mystery masks.", "").flag(ItemFlag.HIDE_ATTRIBUTES);
    }

    public boolean isRandomItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.SKULL_ITEM && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().contains("Mask") && itemStack.getItemMeta().hasLore() && itemStack.getItemMeta().getLore().size() >= 8 && itemStack.getItemMeta().getLore().get(7).endsWith("mystery masks."));
    }

    public Mask getByName(String name) {
        return this.masks.get(name.toLowerCase());
    }
}


 