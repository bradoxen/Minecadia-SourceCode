package org.infusedpvp.features.types.event.stronghold.data;

import com.google.common.collect.ImmutableList;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.DedicatedPlayerList;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockBreakAnimation;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;

public class StrongholdBlock {
    private final Material m;

    private int durability;

    private Block block;

    public Material getM() {
        return this.m;
    }

    public void setDurability(int durability) {
        this.durability = durability;
    }

    public int getDurability() {
        return this.durability;
    }

    public void setBlock(Block block) {
        this.block = block;
    }

    public Block getBlock() {
        return this.block;
    }

    public void setDestroyPacketData(List<Integer> destroyPacketData) {
        this.destroyPacketData = destroyPacketData;
    }

    private List<Integer> destroyPacketData = ImmutableList.of(10, 9, 8, 7, 6, 5, 4, 3, 2, 1);

    public List<Integer> getDestroyPacketData() {
        return this.destroyPacketData;
    }

    public StrongholdBlock(Location location) {
        this.durability = 11;
        this.block = location.getBlock();
        this.m = this.block.getType();
    }

    public void handleBreak(Player player) {
        if (this.durability <= 0) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StrongholdFeature.class).prefix("You have removed this stronghold block."));
            FeatureManager.getInstance().getByClass(StrongholdFeature.class).getManager().getToReplace().add(this);
            this.block.setType(Material.AIR);
            return;
        }
        this.durability--;
        updateBlockPacket(this.durability);
        player.sendMessage(FeatureManager.getInstance().getByClass(StrongholdFeature.class).prefix("The current block durability is {0}.", this.durability));
    }

    public boolean isValid(Block block) {
        return (block != null && block.getType() != Material.AIR && !block.isLiquid());
    }

    public void resetDurability() {
        this.durability = 11;
    }

    public void updateBlockPacket(int durability) {
        int data = this.destroyPacketData.indexOf(durability);
        if (data == -1)
            return;
        AtomicInteger count = new AtomicInteger();
        int dimension = (((CraftWorld) this.block.getWorld()).getHandle()).dimension;
        DedicatedPlayerList list = ((CraftServer) Bukkit.getServer()).getHandle();
        PacketPlayOutBlockBreakAnimation animation = new PacketPlayOutBlockBreakAnimation(count.getAndIncrement(), new BlockPosition(this.block.getX(), this.block.getY(), this.block.getZ()), data);
        list.sendPacketNearby(this.block.getX(), this.block.getY(), this.block.getZ(), 30.0D, dimension, animation);
    }
}


