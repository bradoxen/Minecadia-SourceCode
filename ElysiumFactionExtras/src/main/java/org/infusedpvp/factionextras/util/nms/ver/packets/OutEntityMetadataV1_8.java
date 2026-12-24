package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayOutEntityMetadata;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutEntityMetadata;

public class OutEntityMetadataV1_8 implements NMSOutEntityMetadata {
    private final PacketPlayOutEntityMetadata packet;

    public OutEntityMetadataV1_8(PacketPlayOutEntityMetadata packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }
}