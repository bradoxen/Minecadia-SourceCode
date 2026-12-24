package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockChange;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutBlockChange;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandle;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandles;
import org.infusedpvp.factionextras.util.nms.struct.Position;

public class OutBlockChangeV1_8 implements NMSOutBlockChange {
    private static final FieldHandle<BlockPosition> POSITION_FIELD = (FieldHandle<BlockPosition>) FieldHandles.getHandle("a", PacketPlayOutBlockChange.class);
    private final PacketPlayOutBlockChange packet;

    public OutBlockChangeV1_8(PacketPlayOutBlockChange packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public Position getPosition() {
        BlockPosition blockPosition = POSITION_FIELD.get(this.packet);
        return new Position(blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());
    }
}