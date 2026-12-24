package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayInBlockDig;
import org.infusedpvp.factionextras.util.nms.packets.NMSInBlockDig;
import org.infusedpvp.factionextras.util.nms.struct.Position;

public class InBlockDigV1_8 implements NMSInBlockDig {
    private final PacketPlayInBlockDig packet;

    public InBlockDigV1_8(PacketPlayInBlockDig packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public Position getPosition() {
        return new Position(this.packet.a().getX(), this.packet.a().getY(), this.packet.a().getZ());
    }

    public DigType getDigType() {
        switch (this.packet.c()) {
            case DROP_ITEM:
                return DigType.DROP_ITEM;
            case DROP_ALL_ITEMS:
                return DigType.DROP_ALL;
            case RELEASE_USE_ITEM:
                return DigType.RELEASE;
            case STOP_DESTROY_BLOCK:
                return DigType.STOP;
            case ABORT_DESTROY_BLOCK:
                return DigType.ABORT;
            case START_DESTROY_BLOCK:
                return DigType.START;
        }
        return null;
    }
}