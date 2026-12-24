package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutSpawnEntityLiving;

public class OutSpawnEntityLivingV1_8 implements NMSOutSpawnEntityLiving {
    private final PacketPlayOutSpawnEntityLiving packet;

    public OutSpawnEntityLivingV1_8(PacketPlayOutSpawnEntityLiving packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }
}