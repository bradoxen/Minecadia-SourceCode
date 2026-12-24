package org.infusedpvp.features.types.event.outpost.outposts;

import com.google.common.collect.ImmutableList;
import com.massivecraft.factions.Faction;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.features.types.event.outpost.data.Outpost;

public class EquinoxOutpost extends Outpost {
    public EquinoxOutpost() {
        super("Equinox", ChatColor.GOLD);
    }

    public String getDescription() {
        return "The time of the Equinox is coming closer and closer. It is time for day and night to become equals.";
    }

    public Rarity getHighestRarity() {
        return Rarity.LEGENDARY;
    }

    public Location getSpawnLocation() {
        return new Location(Bukkit.getWorld("world_outpost"), -145.5D, 43.0D, 45.5D, 0.0F, 0.0F);
    }

    public Location getHologramLocation() {
        return new Location(Bukkit.getWorld("world_outpost"), 0.5D, 35.0D, 22.5D);
    }

    public int getDisplaySlot() {
        return 13;
    }

    public ItemStack getDisplayStack() {
        return new ItemStack(Material.ENDER_PORTAL_FRAME);
    }

    public List<String> getDisplayLimits() {
        return ImmutableList.of("&f• <= Legendary Enchants");
    }

    public double getSellMultiplier() {
        return 10.0D;
    }

    public double getDamageReduction() {
        return 5.0D;
    }

    public List<String> getDisplayRewards() {
        return Arrays.asList("&f• Enjoy a 5% damage reduction from all enemies", "&f• No CoinFlip Tax", "&f• 25% Holy White Scroll Negation", "&f• -25% Soul Gem Usage", "&f• +10% Sell Multiplier");
    }

    public void onCapture(Faction controller) {
    }
}


