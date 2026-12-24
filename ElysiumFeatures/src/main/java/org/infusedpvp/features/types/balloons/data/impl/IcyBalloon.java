package org.infusedpvp.features.types.balloons.data.impl;

import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.Balloon;

public class IcyBalloon extends Balloon implements Listener {
    private final List<BlockFace> FACES = Lists.newArrayList(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.UP);

    private final Map<UUID, List<Block>> blocksMap;

    public IcyBalloon() {
        super("Icy", ChatColor.DARK_AQUA);
        this.blocksMap = new HashMap<>();
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Immune to Deathbringer damage.", "&3Ice Trap Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fI'm a frozen glacier, wrist full of frozen water.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTBmODczNDBkMWQ0N2YzOTNiOTNiMjZiYjIxNDQ0OGY2YWJhYjUwZDljOTYwZTQzZGE0ZDM4ZWVlZjVmMGFlZCJ9fX0=");
    }

    public String getDisplayName() {
        return "&3&lIcy &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Ice Trap");
        Player target = Bukkit.getPlayer(FeaturesPlugin.getInstance().getLastHitCache().getLastHitPlayer(user.getUniqueId()));

        if (target == null)
            return;

        List<Block> blocks = new ArrayList<>();
        Block bottom = target.getLocation().getBlock().getRelative(BlockFace.DOWN);

        if (bottom.getType() == Material.AIR) {
            bottom.setType(Material.ICE);
            bottom.setMetadata("frostbiteBlock", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            blocks.add(bottom);
        }

        for (BlockFace face : this.FACES) {
            Block block = target.getEyeLocation().getBlock().getRelative(face);
            if (block.getType() != Material.AIR)
                continue;

            block.setType(Material.ICE);
            block.setMetadata("frostbiteBlock", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            blocks.add(block);
        }

        this.blocksMap.put(user.getUniqueId(), blocks);

        RunnableBuilder.bind(() -> {
            List<Block> storedBlocks = this.blocksMap.remove(user.getUniqueId());
            if (storedBlocks != null)
                for (Block block : storedBlocks) {
                    if (block.getType() == Material.ICE && block.hasMetadata("frostbiteBlock")) {
                        block.setType(Material.AIR);
                        block.removeMetadata("frostbiteBlock", FeaturesPlugin.getInstance());
                    }
                }
        }).runSyncLater(100L);
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("deathbringerImmune", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("deathbringerImmune", FeaturesPlugin.getInstance());
    }
}


