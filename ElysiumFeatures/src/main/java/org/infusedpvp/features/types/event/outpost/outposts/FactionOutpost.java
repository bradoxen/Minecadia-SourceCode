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

public class FactionOutpost extends Outpost {
    public FactionOutpost() {
        super("Faction", ChatColor.GREEN);
    }

    public String getDescription() {
        return "An outpost made for base faction orientated players to gain specific buffs";
    }

    public Rarity getHighestRarity() {
        return Rarity.CURSED;
    }

    public Location getSpawnLocation() {
        return new Location(Bukkit.getWorld("world_outpost"), -145.5D, 43.0D, 45.5D, 0.0F, 0.0F);
    }

    public Location getHologramLocation() {
        return new Location(Bukkit.getWorld("world_outpost"), 0.5D, 35.0D, 22.5D);
    }

    public int getDisplaySlot() {
        return 14;
    }

    public ItemStack getDisplayStack() {
        return new ItemStack(Material.EMERALD);
    }

    public List<String> getDisplayLimits() {
        return ImmutableList.of("&f• <= Legendary Enchants");
    }

    public double getSellMultiplier() {
        return 10.0D;
    }

    public List<String> getDisplayRewards() {
        return Arrays.asList("&f• +10% Sell Multiplier");
    }

    public void onCapture(Faction controller) {
    }
}


