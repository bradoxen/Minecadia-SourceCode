package org.infusedpvp.features.types.clickitems;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.clickitems.items.DeathNoteItem;
import org.infusedpvp.features.types.clickitems.items.MysteryAdminItem;
import org.infusedpvp.features.types.clickitems.items.MysteryMobSpawnerItem;
import org.infusedpvp.features.types.clickitems.items.MysteryPetCommonLevel100Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetCommonLevel25Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetCommonLevel50Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetCommonLevel75Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetLevel100Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetLevel25Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetLevel50Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetLevel75Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetMythicLevel100Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetMythicLevel25Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetMythicLevel50Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetMythicLevel75Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetRareLevel100Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetRareLevel25Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetRareLevel50Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetRareLevel75Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetSeasonalLevel100Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetSeasonalLevel25Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetSeasonalLevel50Item;
import org.infusedpvp.features.types.clickitems.items.MysteryPetSeasonalLevel75Item;
import org.infusedpvp.features.types.clickitems.items.ResetCrewItem;

public class ClickItemFeature extends Feature {
    private final Map<String, ClickItem> clickItems;

    public Map<String, ClickItem> getClickItems() {
        return this.clickItems;
    }

    public ClickItemFeature() {
        super("Click_Items", "&6&lClick Items &8➼ &7");
        this.clickItems = new HashMap<>();
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(ClickItem.class, c -> {
            String arg = c.popFirstArg();
            ClickItem clickItem = this.clickItems.get(arg.toLowerCase());
            if (clickItem != null)
                return clickItem;
            throw new InvalidCommandArgument(prefix("&cThe click item '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("clickitems", c -> this.clickItems.values().stream().map(ClickItem::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ClickItemCommand(this));
        registerListener(new ClickItemListener(this));
        registerItems();
    }

    public void registerItems() {
        registerItem(new MysteryPetCommonLevel25Item());
        registerItem(new MysteryPetCommonLevel50Item());
        registerItem(new MysteryPetCommonLevel75Item());
        registerItem(new MysteryPetCommonLevel100Item());
        registerItem(new MysteryPetRareLevel25Item());
        registerItem(new MysteryPetRareLevel50Item());
        registerItem(new MysteryPetRareLevel75Item());
        registerItem(new MysteryPetRareLevel100Item());
        registerItem(new MysteryPetMythicLevel25Item());
        registerItem(new MysteryPetMythicLevel50Item());
        registerItem(new MysteryPetMythicLevel75Item());
        registerItem(new MysteryPetMythicLevel100Item());
        registerItem(new MysteryPetSeasonalLevel25Item());
        registerItem(new MysteryPetSeasonalLevel50Item());
        registerItem(new MysteryPetSeasonalLevel75Item());
        registerItem(new MysteryPetSeasonalLevel100Item());
        registerItem(new MysteryPetLevel25Item());
        registerItem(new MysteryPetLevel50Item());
        registerItem(new MysteryPetLevel75Item());
        registerItem(new MysteryPetLevel100Item());
        registerItem(new MysteryAdminItem());
        registerItem(new MysteryMobSpawnerItem());
        registerItem(new DeathNoteItem());
        registerItem(new ResetCrewItem());
    }

    public void onDisable() {
        this.clickItems.clear();
    }

    public void registerItem(ClickItem clickItem) {
        this.clickItems.put(clickItem.getName().toLowerCase(), clickItem);
        if (clickItem instanceof Listener)
            Bukkit.getServer().getPluginManager().registerEvents((Listener) clickItem, FeaturesPlugin.getInstance());
    }

    public ClickItem getByName(String name) {
        return this.clickItems.get(name.toLowerCase());
    }
}


