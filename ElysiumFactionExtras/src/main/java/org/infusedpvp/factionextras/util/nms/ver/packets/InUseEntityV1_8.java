package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayInUseEntity;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Entity;
import org.infusedpvp.factionextras.util.nms.packets.NMSInUseEntity;

public class InUseEntityV1_8 implements NMSInUseEntity {
    private final PacketPlayInUseEntity packet;

    public InUseEntityV1_8(PacketPlayInUseEntity packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public Entity getInteractedEntity(World world) {
        net.minecraft.server.v1_8_R3.Entity a = this.packet.a(((CraftWorld) world).getHandle());
        return (a == null) ? null : a.getBukkitEntity();
    }
}