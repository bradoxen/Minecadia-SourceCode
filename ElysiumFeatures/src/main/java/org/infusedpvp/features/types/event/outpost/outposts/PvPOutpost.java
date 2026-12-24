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

public class PvPOutpost extends Outpost {
    public PvPOutpost() {
        super("PvP", ChatColor.AQUA);
    }

    public String getDescription() {
        return "An outpost made for PvP orientated players to gain specific buffs";
    }

    public Rarity getHighestRarity() {
        return Rarity.CURSED;
    }

    public Location getSpawnLocation() {
        return new Location(Bukkit.getWorld("world_outpost2"), -145.5D, 43.0D, 45.5D, 0.0F, 0.0F);
    }

    public Location getHologramLocation() {
        return new Location(Bukkit.getWorld("world_outpost2"), 0.5D, 35.0D, 22.5D);
    }

    public int getDisplaySlot() {
        return 12;
    }

    public ItemStack getDisplayStack() {
        return new ItemStack(Material.GOLD_SWORD);
    }

    public List<String> getDisplayLimits() {
        return ImmutableList.of("&f• <= Legendary Enchants");
    }

    public double getSellMultiplier() {
        return 0D;
    }

    public double getDamageReduction() {
        return 5.0D;
    }

    public double getDamageMultiplier() { return 5.0D; }

    public List<String> getDisplayRewards() {
        return Arrays.asList("&f• Enjoy a 5% damage reduction from all enemies", "&f• Deal an extra 10% damage to all enemies", "&f• -25% Soul Gem Usage", "&f• +5% Pet Negation");
    }

    public void onCapture(Faction controller) {
    }
}


