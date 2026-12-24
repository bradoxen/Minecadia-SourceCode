package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntity;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutSpawnEntity;

public class OutSpawnEntityV1_8 implements NMSOutSpawnEntity {
    private final PacketPlayOutSpawnEntity packet;

    public OutSpawnEntityV1_8(PacketPlayOutSpawnEntity packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }
}