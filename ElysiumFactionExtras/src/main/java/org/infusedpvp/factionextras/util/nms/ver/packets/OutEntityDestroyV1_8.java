package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutEntityDestroy;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandle;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandles;

public class OutEntityDestroyV1_8 implements NMSOutEntityDestroy {
    private static final FieldHandle handle = FieldHandles.getHandle("a", PacketPlayOutEntityDestroy.class);
    private final PacketPlayOutEntityDestroy packet;

    public OutEntityDestroyV1_8(PacketPlayOutEntityDestroy packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public int[] getToDestroy() {
        return (int[]) handle.get(this.packet);
    }
}