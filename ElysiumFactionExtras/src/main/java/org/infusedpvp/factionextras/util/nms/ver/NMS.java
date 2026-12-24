package org.infusedpvp.factionextras.util.nms.ver;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.util.CraftMagicNumbers;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.packets.NMSPacket;
import org.infusedpvp.factionextras.util.nms.server.NMSServer;
import org.infusedpvp.factionextras.util.nms.ver.access.*;
import org.infusedpvp.factionextras.util.nms.ver.block.BlockDispenserV1_8;
import org.infusedpvp.factionextras.util.nms.ver.block.BlockV1_8;
import org.infusedpvp.factionextras.util.nms.ver.packets.*;
import org.infusedpvp.factionextras.util.nms.ver.server.ServerV1_8;
import org.infusedpvp.factionextras.util.nms.ver.world.WorldV1_8;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;
import org.infusedpvp.factionextras.util.nms.access.*;

public class NMS implements NMSAccess {
    private final MagicNumbersV1_8 magicNumbersV1_8;

    private final MagicPacketsV1_8 magicPacketsV1_8;

    private final MagicEntitiesV1_8 magicEntitiesV1_8;

    private final MagicItemsV1_8 magicItemsV1_8;

    private final MagicEventsV1_8 magicEventsV1_8;

    private final ServerV1_8 server;

    public NMS(Plugin plugin) {
        this.magicNumbersV1_8 = new MagicNumbersV1_8();
        this.magicPacketsV1_8 = new MagicPacketsV1_8();
        this.magicEntitiesV1_8 = new MagicEntitiesV1_8();
        this.magicItemsV1_8 = new MagicItemsV1_8();
        this.magicEventsV1_8 = new MagicEventsV1_8();
        this.server = new ServerV1_8();
    }

    public NMSServer getMinecraftServer() {
        return this.server;
    }

    public NMSWorld getWorld(World world) {
        return new WorldV1_8(((CraftWorld) world).getHandle());
    }

    public NMSMagicNumberAccess getMagicNumbers() {
        return this.magicNumbersV1_8;
    }

    public NMSPacket wrapPacket(Object packet) {
        if (packet instanceof PacketPlayInUseEntity)
            return new InUseEntityV1_8((PacketPlayInUseEntity) packet);
        if (packet instanceof PacketPlayInBlockPlace)
            return new InBlockPlaceV1_8((PacketPlayInBlockPlace) packet);
        if (packet instanceof PacketPlayInBlockDig)
            return new InBlockDigV1_8((PacketPlayInBlockDig) packet);
        if (packet instanceof PacketPlayInWindowClick)
            return new InWindowClickV1_8((PacketPlayInWindowClick) packet);
        if (packet instanceof PacketPlayInSetCreativeSlot)
            return new InSetCreativeSlotV1_8((PacketPlayInSetCreativeSlot) packet);
        if (packet instanceof PacketPlayOutEntityDestroy)
            return new OutEntityDestroyV1_8((PacketPlayOutEntityDestroy) packet);
        if (packet instanceof PacketPlayOutEntityStatus)
            return new OutEntityStatusV1_8((PacketPlayOutEntityStatus) packet);
        if (packet instanceof PacketPlayOutBlockBreakAnimation)
            return new OutBreakAnimationV1_8((PacketPlayOutBlockBreakAnimation) packet);
        if (packet instanceof PacketPlayOutSpawnEntity)
            return new OutSpawnEntityV1_8((PacketPlayOutSpawnEntity) packet);
        if (packet instanceof PacketPlayOutEntityMetadata)
            return new OutEntityMetadataV1_8((PacketPlayOutEntityMetadata) packet);
        if (packet instanceof PacketPlayOutSpawnEntityLiving)
            return new OutSpawnEntityLivingV1_8((PacketPlayOutSpawnEntityLiving) packet);
        if (packet instanceof PacketPlayOutMultiBlockChange)
            return new OutMultiBlockChangeV1_8((PacketPlayOutMultiBlockChange) packet);
        if (packet instanceof PacketPlayOutBlockChange)
            return new OutBlockChangeV1_8((PacketPlayOutBlockChange) packet);
        if (packet instanceof PacketPlayOutEntityEffect)
            return new OutEntityEffectV1_8((PacketPlayOutEntityEffect) packet);
        if (packet instanceof PacketPlayOutRemoveEntityEffect)
            return new OutRemoveEntityEffectV1_8((PacketPlayOutRemoveEntityEffect) packet);
        return null;
    }

    public NMSBlock getBlock(Material material) {
        switch (material) {
            case DISPENSER:
                return new BlockDispenserV1_8((BlockDispenser) Blocks.DISPENSER);
        }
        return new BlockV1_8(CraftMagicNumbers.getBlock(material));
    }

    public NMSMagicEntities getMagicEntities() {
        return this.magicEntitiesV1_8;
    }

    public NMSMagicPackets getMagicPackets() {
        return this.magicPacketsV1_8;
    }

    public NMSMagicItems getMagicItems() {
        return this.magicItemsV1_8;
    }

    public NMSMagicEvents getMagicEvents() {
        return this.magicEventsV1_8;
    }

    public void teleportPlayerNoEvent(Player player, Location location) {
        if (player.getVehicle() != null)
            player.getVehicle().eject();
        WorldServer toWorld = ((CraftWorld) location.getWorld()).getHandle();
        WorldServer fromWorld = ((CraftWorld) player.getWorld()).getHandle();
        EntityPlayer entityPlayer = ((CraftPlayer) player).getHandle();
        if (toWorld == fromWorld) {
            entityPlayer.playerConnection.teleport(location);
        } else {
            MinecraftServer.getServer().getPlayerList().moveToWorld(entityPlayer, toWorld.dimension, true, location, true);
        }
    }

    public void sendActionBar(Player player, String string) {
        PacketPlayOutChat chat = new PacketPlayOutChat(IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + string + "\"}"), (byte) 2);
        (((CraftPlayer) player).getHandle()).playerConnection.sendPacket(chat);
    }

    public void sendTitle(Player player, String title, String subtitle, int fadeInTime, int showTime, int fadeOutTime) {
        PacketPlayOutTitle packetOutTitle = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.TITLE, IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + title + "\"}"), fadeInTime, showTime, fadeOutTime);
        PacketPlayOutTitle packetOutSubtitle = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.SUBTITLE, IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + title + "\"}"), fadeInTime, showTime, fadeOutTime);
        PacketPlayOutTitle packetOutTimes = new PacketPlayOutTitle(fadeInTime, showTime, fadeOutTime);
        (((CraftPlayer) player).getHandle()).playerConnection.sendPacket(packetOutTitle);
        (((CraftPlayer) player).getHandle()).playerConnection.sendPacket(packetOutSubtitle);
        (((CraftPlayer) player).getHandle()).playerConnection.sendPacket(packetOutTimes);
    }

    public long getCurrentTick() {
        return MinecraftServer.currentTick;
    }
}

