package org.infusedpvp.features.types.itemfilter.data;

import com.google.common.collect.ImmutableSet;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;

public enum ItemFilterCategory {
    EQUIPMENT("Equipment", ChatColor.AQUA, 10, Material.DIAMOND_CHESTPLATE, ImmutableSet.of(new ItemStack(Material.LEATHER_HELMET), new ItemStack(Material.GOLD_HELMET), new ItemStack(Material.IRON_HELMET), new ItemStack(Material.DIAMOND_HELMET), new ItemStack(Material.LEATHER_CHESTPLATE), new ItemStack(Material.GOLD_CHESTPLATE), new ItemStack[]{
            new ItemStack(Material.IRON_CHESTPLATE), new ItemStack(Material.DIAMOND_CHESTPLATE), new ItemStack(Material.LEATHER_LEGGINGS), new ItemStack(Material.GOLD_LEGGINGS), new ItemStack(Material.IRON_LEGGINGS), new ItemStack(Material.DIAMOND_LEGGINGS), new ItemStack(Material.LEATHER_BOOTS), new ItemStack(Material.GOLD_BOOTS), new ItemStack(Material.IRON_BOOTS), new ItemStack(Material.DIAMOND_BOOTS),
            new ItemStack(Material.WOOD_SWORD), new ItemStack(Material.IRON_SWORD), new ItemStack(Material.GOLD_SWORD), new ItemStack(Material.DIAMOND_SWORD), new ItemStack(Material.WOOD_AXE), new ItemStack(Material.IRON_AXE), new ItemStack(Material.GOLD_AXE), new ItemStack(Material.DIAMOND_AXE), new ItemStack(Material.BOW), new ItemStack(Material.ARROW),
            new ItemStack(Material.ENDER_PEARL), Potion.fromDamage(16421).toItemStack(1), new ItemStack(Material.SKULL_ITEM, 1, (short) SkullType.PLAYER.ordinal())})),
    RAIDING("Raiding", ChatColor.RED, 11, Material.REDSTONE, ImmutableSet.of(new ItemStack(Material.REDSTONE), new ItemStack(Material.REDSTONE_ORE), new ItemStack(Material.REDSTONE_LAMP_OFF), new ItemStack(Material.REDSTONE_TORCH_ON), new ItemStack(Material.REDSTONE_COMPARATOR), new ItemStack(Material.DIODE), new ItemStack[]{
            new ItemStack(Material.LAVA_BUCKET), new ItemStack(Material.WATER_BUCKET), new ItemStack(Material.TNT), new ItemStack(Material.WEB), new ItemStack(Material.HOPPER), new ItemStack(Material.FLINT_AND_STEEL), new ItemStack(Material.SPONGE), new ItemStack(Material.ICE), new ItemStack(Material.PACKED_ICE), new ItemStack(Material.DISPENSER),
            new ItemStack(Material.DROPPER), new ItemStack(Material.MONSTER_EGG, 1, (short) 50), new ItemStack(Material.PISTON_BASE), new ItemStack(Material.PISTON_STICKY_BASE)})),
    SPECIALTY("Specialty", ChatColor.GREEN, 12, Material.MOB_SPAWNER, ImmutableSet.of(new ItemStack(Material.MOB_SPAWNER), new ItemStack(Material.MONSTER_EGG), new ItemStack(Material.MONSTER_EGG), new ItemStack(Material.CHEST), new ItemStack(Material.TRAPPED_CHEST), new ItemStack(Material.CHEST), new ItemStack[]{
            new ItemStack(Material.ENDER_CHEST), new ItemStack(Material.PAPER), new ItemStack(Material.EMPTY_MAP), new ItemStack(Material.EXP_BOTTLE), new ItemStack(Material.REDSTONE_TORCH_ON), new ItemStack(Material.TORCH), new ItemStack(Material.INK_SACK), new ItemStack(Material.EMERALD), new ItemStack(Material.MAGMA_CREAM), new ItemStack(Material.GOLDEN_APPLE),
            new ItemStack(Material.DIAMOND), new ItemStack(Material.BONE), new ItemStack(Material.ENDER_PEARL)})),
    POTION_SUPPLIES("Potion Supplies", ChatColor.GOLD, 13, Material.GLASS_BOTTLE, ImmutableSet.of(new ItemStack(Material.SPIDER_EYE), new ItemStack(Material.MAGMA_CREAM), new ItemStack(Material.GHAST_TEAR), new ItemStack(Material.SLIME_BALL), new ItemStack(Material.NETHER_STALK), new ItemStack(Material.SPECKLED_MELON), new ItemStack[]{
            new ItemStack(Material.SUGAR), new ItemStack(Material.GLOWSTONE_DUST), new ItemStack(Material.GLOWSTONE), new ItemStack(Material.GOLDEN_CARROT), new ItemStack(Material.POTION), new ItemStack(Material.GLASS_BOTTLE), new ItemStack(Material.WATER_LILY), new ItemStack(Material.CARROT_ITEM), new ItemStack(Material.QUARTZ), new ItemStack(Material.RED_MUSHROOM),
            new ItemStack(Material.APPLE), new ItemStack(Material.BROWN_MUSHROOM), new ItemStack(Material.INK_SACK), new ItemStack(Material.POISONOUS_POTATO), new ItemStack(Material.GOLDEN_APPLE)})),
    FOOD("Food", ChatColor.BLUE, 14, Material.BREAD, ImmutableSet.of(new ItemStack(Material.BONE), new ItemStack(Material.CARROT_ITEM), new ItemStack(Material.PUMPKIN), new ItemStack(Material.MELON), new ItemStack(Material.MELON), new ItemStack(Material.RAW_BEEF), new ItemStack[]{new ItemStack(Material.COOKED_BEEF), new ItemStack(Material.PORK), new ItemStack(Material.GRILLED_PORK), new ItemStack(Material.SUGAR_CANE), new ItemStack(Material.CACTUS), new ItemStack(Material.GOLDEN_APPLE), new ItemStack(Material.SEEDS), new ItemStack(Material.PUMPKIN_SEEDS), new ItemStack(Material.MELON_SEEDS)})),
    ORES("Ores", ChatColor.LIGHT_PURPLE, 15, Material.COAL_ORE, ImmutableSet.of(new ItemStack(Material.COAL_ORE), new ItemStack(Material.COAL), new ItemStack(Material.COAL_BLOCK), new ItemStack(Material.GOLD_ORE), new ItemStack(Material.GOLD_INGOT), new ItemStack(Material.GOLD_BLOCK), new ItemStack[]{
            new ItemStack(Material.IRON_ORE), new ItemStack(Material.IRON_INGOT), new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.LAPIS_ORE), new ItemStack(Material.INK_SACK, 1, (short) 4), new ItemStack(Material.LAPIS_BLOCK), new ItemStack(Material.REDSTONE_ORE), new ItemStack(Material.REDSTONE), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.EMERALD_ORE),
            new ItemStack(Material.EMERALD), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.DIAMOND_ORE), new ItemStack(Material.DIAMOND), new ItemStack(Material.DIAMOND_BLOCK)})),
    OTHER("Other", ChatColor.GRAY, 16, Material.GRASS, Collections.emptySet());

    ItemFilterCategory(String name, ChatColor color, int displaySlot, Material displayMat, Set<ItemStack> items) {
        this.name = name;
        this.color = color;
        this.displaySlot = displaySlot;
        this.displayMat = displayMat;
        this.items = items;
    }

    private final String name;

    private final ChatColor color;

    private final int displaySlot;

    private final Material displayMat;

    private final Set<ItemStack> items;

    public String getName() {
        return this.name;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public int getDisplaySlot() {
        return this.displaySlot;
    }

    public Material getDisplayMat() {
        return this.displayMat;
    }

    public Set<ItemStack> getItems() {
        return this.items;
    }

    public static ItemFilterCategory getByItem(ItemStack itemStack) {
        return Arrays.stream(values()).filter(category -> category.getItems().contains(itemStack)).findFirst().orElse(OTHER);
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + this.name;
    }
}


 