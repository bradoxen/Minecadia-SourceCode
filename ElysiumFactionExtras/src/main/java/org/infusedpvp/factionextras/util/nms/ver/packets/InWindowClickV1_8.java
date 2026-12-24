package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayInWindowClick;
import org.infusedpvp.factionextras.util.nms.packets.NMSInWindowClick;

public class InWindowClickV1_8 implements NMSInWindowClick {
    private final PacketPlayInWindowClick packet;

    public InWindowClickV1_8(PacketPlayInWindowClick packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public int getSlot() {
        return this.packet.b();
    }
}