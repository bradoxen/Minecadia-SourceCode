package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayInBlockPlace;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.factionextras.util.nms.packets.NMSInBlockPlace;
import org.infusedpvp.factionextras.util.nms.struct.Direction;
import org.infusedpvp.factionextras.util.nms.struct.Position;

public class InBlockPlaceV1_8 implements NMSInBlockPlace {
    private final PacketPlayInBlockPlace packet;

    public InBlockPlaceV1_8(PacketPlayInBlockPlace packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public ItemStack getItemStack(Player player) {
        return CraftItemStack.asBukkitCopy(this.packet.getItemStack());
    }

    public Position getPosition() {
        return new Position(this.packet.a().getX(), this.packet.a().getY(), this.packet.a().getZ());
    }

    public Direction getFace() {
        return Direction.fromOrdinal(this.packet.getFace());
    }
}