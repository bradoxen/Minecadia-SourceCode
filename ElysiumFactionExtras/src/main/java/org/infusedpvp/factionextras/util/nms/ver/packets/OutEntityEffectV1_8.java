package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEffect;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutEntityEffect;

public class OutEntityEffectV1_8 implements NMSOutEntityEffect {
    private final PacketPlayOutEntityEffect packet;

    public OutEntityEffectV1_8(PacketPlayOutEntityEffect packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }
}