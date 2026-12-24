package org.infusedpvp.features.types.itemfilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.itemfilter.data.ItemFilter;
import org.infusedpvp.features.types.itemfilter.data.ItemFilterCategory;

public class ItemFilterFeature extends Feature {
    private final Map<UUID, ItemFilter> filters;

    public ItemFilterFeature() {
        super("ItemFilter", "&b&lItem Filter &8➼ &7");
        this.filters = new HashMap<>();
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerStaticCompletion("filterItems", (Arrays.stream(ItemFilterCategory.values()).map(ItemFilterCategory::getItems).flatMap(Collection::stream).collect(Collectors.toList())).stream().map(itemStack -> {
            try {
                return FeaturesPlugin.getInstance().getEssentials().getItemDb().name(itemStack);
            } catch (Exception ex) {
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList()));

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("filteredItems", c -> {
            ItemFilter itemFilter = getFilter(c.getPlayer());
            if (itemFilter == null)
                return Collections.emptyList();
            List<String> filteredItems = new ArrayList<>();
            List<String> list = new ArrayList<>();
            itemFilter.getFilter().forEach((id, durabilities) -> durabilities.forEach(durability -> {
                ItemStack itemStack = new ItemStack(Material.getMaterial(id), 1, durability);
                list.add(FeaturesPlugin.getInstance().getEssentials().getItemDb().name(itemStack));
            }));
            return filteredItems;
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ItemFilterCommand(this));
        registerListener(new ItemFilterListener(this));
    }

    public void onDisable() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            ItemFilter f = getFilters().remove(p.getUniqueId());
            if (f != null)
                f.save();
        }
    }

    public ItemFilter getFilter(Player player) {
        return getFilter(player, false);
    }

    public ItemFilter getFilter(Player player, boolean create) {
        if (create)
            return this.filters.computeIfAbsent(player.getUniqueId(), id -> new ItemFilter(player));
        return this.filters.get(player.getUniqueId());
    }

    public Map<UUID, ItemFilter> getFilters() {
        return this.filters;
    }
}


