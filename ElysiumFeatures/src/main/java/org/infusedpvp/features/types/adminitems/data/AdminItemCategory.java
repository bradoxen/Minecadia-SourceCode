package org.infusedpvp.features.types.adminitems.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public enum AdminItemCategory {
    ARMOR("Armor", buildItem(Material.DIAMOND_CHESTPLATE, ChatColor.GREEN, "Armor")),
    HOOK("Hooks", buildItem(Material.DIAMOND_HOE, ChatColor.AQUA, "Hooks")),
    SWORD("Swords", buildItem(Material.DIAMOND_SWORD, ChatColor.AQUA, "Swords")),
    AXE("Axes", buildItem(Material.DIAMOND_AXE, ChatColor.WHITE, "Axes")),
    BOW("Bows", buildItem(Material.BOW, ChatColor.AQUA, "Bows")),
    ROD("Rods", buildItem(Material.FISHING_ROD, ChatColor.AQUA, "Rods")),
    MASK("Masks", buildItem(Material.SKULL_ITEM, ChatColor.YELLOW, "Masks")),
    MISCELLANEOUS("Miscellaneous", buildItem(Material.STICK, ChatColor.GREEN, "Miscellaneous"));

    private final String internal;

    private final ItemStack display;

    AdminItemCategory(String internal, ItemStack display) {
        this.internal = internal;
        this.display = display;
    }

    public static ItemStack buildItem(Material material, ChatColor color, String name) {
        ItemBuilder builder = material.name().contains("SKULL") ? new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjM4YzUzZTY2ZjI4Y2YyYzdmYjE1MjNjOWU1ZGUxYWUwY2Y0ZDdhMWZhZjU1M2U3NTI0OTRhOGQ2ZDJlMzIifX19").name(color + name) : new ItemBuilder(material).name(color + name);
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("&7Click to see all of the");
        lore.add("&7available &f" + name.toLowerCase() + " &7admin items.");
        lore.add("");
        builder.lore(lore);
        return builder;
    }

    public static AdminItemCategory getByName(String name) {
        return Arrays.stream(values()).filter(adminItemCategory -> name.equalsIgnoreCase(adminItemCategory.name())).findFirst().orElse(null);
    }

    public String getInternal() {
        return this.internal;
    }

    public ItemStack getDisplay() {
        return this.display;
    }

    public String getName() {
        return this.internal;
    }
}


