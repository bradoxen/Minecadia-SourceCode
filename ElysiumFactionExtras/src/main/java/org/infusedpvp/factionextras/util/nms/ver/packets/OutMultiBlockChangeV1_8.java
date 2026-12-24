package org.infusedpvp.factionextras.util.nms.ver.packets;

import com.google.common.collect.Lists;
import net.minecraft.server.v1_8_R3.ChunkCoordIntPair;
import net.minecraft.server.v1_8_R3.PacketPlayOutMultiBlockChange;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutMultiBlockChange;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandle;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandles;
import org.infusedpvp.factionextras.util.nms.struct.Position;

import java.util.List;

public class OutMultiBlockChangeV1_8 implements NMSOutMultiBlockChange {
    private static final FieldHandle<ChunkCoordIntPair> CC_FIELD = (FieldHandle<ChunkCoordIntPair>) FieldHandles.getHandle("a", PacketPlayOutMultiBlockChange.class);
    private static final FieldHandle<PacketPlayOutMultiBlockChange.MultiBlockChangeInfo[]> BLOCK_CHANGE_INFO = (FieldHandle<PacketPlayOutMultiBlockChange.MultiBlockChangeInfo[]>) FieldHandles.getHandle("b", PacketPlayOutMultiBlockChange.class);
    private static final int X_BITS = 61440;
    private static final int Z_BITS = 3840;
    private static final int Y_BITS = 255;
    private final PacketPlayOutMultiBlockChange packet;

    public OutMultiBlockChangeV1_8(PacketPlayOutMultiBlockChange packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public List<Position> getPositions() {
        ChunkCoordIntPair cc = CC_FIELD.get(this.packet);
        PacketPlayOutMultiBlockChange.MultiBlockChangeInfo[] array = BLOCK_CHANGE_INFO.get(this.packet);
        List<Position> all = Lists.newArrayList();
        int blockX = cc.x << 4;
        int blockZ = cc.z << 4;
        for (PacketPlayOutMultiBlockChange.MultiBlockChangeInfo changeInfo : array) {
            int x = changeInfo.b() & 0xF000;
            int y = changeInfo.b() & 0xFF;
            int z = changeInfo.b() & 0xF00;
            all.add(new Position(x + blockX, y, z + blockZ));
        }
        return all;
    }
}