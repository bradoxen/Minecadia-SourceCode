package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayOutRemoveEntityEffect;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutEntityEffect;

public class OutRemoveEntityEffectV1_8 implements NMSOutEntityEffect {
    private final PacketPlayOutRemoveEntityEffect packet;

    public OutRemoveEntityEffectV1_8(PacketPlayOutRemoveEntityEffect packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }
}