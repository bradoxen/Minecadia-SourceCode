package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockBreakAnimation;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutBreakAnimation;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandle;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandles;
import org.infusedpvp.factionextras.util.nms.struct.Position;

public class OutBreakAnimationV1_8 implements NMSOutBreakAnimation {
    private static final FieldHandle<Integer> ID_HANDLE = (FieldHandle<Integer>) FieldHandles.getHandle("a", PacketPlayOutBlockBreakAnimation.class);
    private static final FieldHandle<BlockPosition> POSITION_HANDLE = (FieldHandle<BlockPosition>) FieldHandles.getHandle("b", PacketPlayOutBlockBreakAnimation.class);
    private static final FieldHandle<Integer> STAGE_HANDLE = (FieldHandle<Integer>) FieldHandles.getHandle("c", PacketPlayOutBlockBreakAnimation.class);
    private final PacketPlayOutBlockBreakAnimation packet;

    public OutBreakAnimationV1_8(PacketPlayOutBlockBreakAnimation packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public int getEntityID() {
        return ID_HANDLE.get(this.packet);
    }

    public int getBreakStage() {
        return STAGE_HANDLE.get(this.packet);
    }

    public Position getPosition() {
        BlockPosition blockPosition = POSITION_HANDLE.get(this.packet);
        return new Position(blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());
    }
}