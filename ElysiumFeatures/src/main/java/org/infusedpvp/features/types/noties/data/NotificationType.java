package org.infusedpvp.features.types.noties.data;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public enum NotificationType {
    COIN_FLIP("CoinFlip", ChatColor.GREEN, "Don't care who got Heads or Tails?", new ItemStack(Material.EMERALD)),
    ITEM_FLIP("ItemFlip", ChatColor.AQUA, "You jealous of the people who are rich?", new ItemStack(Material.DIAMOND)),
    DEATH_MESSAGES("Death Messages", ChatColor.RED, "Wouldn't you want to know who dies and who lives?", new ItemStack(Material.SKULL_ITEM, 1, (byte) SkullType.PLAYER.ordinal())),
    ENVOYS("Envoys", ChatColor.GREEN, "Bro, why would you disable me?", new ItemStack(Material.CHEST)),
    EVENTS("Events", ChatColor.GOLD, "Come on dude, events are fun!", new ItemStack(Material.DIAMOND_SWORD)),
    LOOTBAG("Lootbag", ChatColor.AQUA, "Are you jealous of the loot others receive?", new ItemStack(Material.ENDER_CHEST)),
    CHALLENGES("Challenges", ChatColor.DARK_AQUA, "Too afraid to compete in challenges?", new ItemStack(Material.FIREBALL)),
    SET_PARTICLES("Set Particles", ChatColor.DARK_AQUA, "Got a shit pc? Then look no further!", new ItemStack(Material.REDSTONE)),
    ENCHANT_SOUNDS("Enchant Sounds", ChatColor.GOLD, "Trust me, I hate the Divine Immolation sound too.", new ItemStack(Material.ANVIL)),
    BOSSES("Bosses", ChatColor.LIGHT_PURPLE, "All these people trying to glitch these bosses really be spamming chat.", new ItemStack(Material.CHEST)),
    DAMAGE_INDICATORS("Damage Indicators", ChatColor.RED, "Man these damage indicators are really getting up in my face.", new ItemStack(Material.REDSTONE)),
    BALLOONS("Balloons", ChatColor.LIGHT_PURPLE, "Clowns are scary. I get IT.", new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjdjNzE0MGRhZDkwZTMwMWFhNThhNDY0Y2E4NDFjOTc4NWRjZTJlMGIzY2QyMjM3OGRkM2JiMGEzNWU3NDczYiJ9fX0=")),
    BALLOON_LEASH("Balloon Leash", ChatColor.GREEN, "Leashes.", new ItemStack(Material.LEASH)),
    ROLL_TICKET("Roll Tickets", ChatColor.YELLOW, "Tired of roll tickets flooding your chat?", new ItemStack(Material.YELLOW_FLOWER)),
    PRIVATE_MESSAGE("Private Dms", ChatColor.AQUA, "Tired of receiving ping noises when messaged?", new ItemStack(Material.BOOK)),
    HYPEBOX("HypeBox Notifications", ChatColor.LIGHT_PURPLE, "Jealous of seeing people open their hype boxes?", new ItemStack(Material.BEACON));

    NotificationType(String name, ChatColor color, String description, ItemStack displayStack) {
        this.name = name;
        this.color = color;
        this.description = description;
        this.displayStack = displayStack;
    }

    private final String name;

    private final ChatColor color;

    private final String description;

    private final ItemStack displayStack;

    public String getName() {
        return this.name;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public String getDescription() {
        return this.description;
    }

    public ItemStack getDisplayStack() {
        return this.displayStack;
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + this.name;
    }
}


