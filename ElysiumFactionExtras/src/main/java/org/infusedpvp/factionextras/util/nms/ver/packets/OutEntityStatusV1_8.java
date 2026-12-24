package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayOutEntityStatus;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.entity.Entity;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutEntityStatus;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandle;
import org.infusedpvp.factionextras.util.nms.reflection.FieldHandles;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;

public class OutEntityStatusV1_8 implements NMSOutEntityStatus {
    private static final FieldHandle<Integer> entityHandle = (FieldHandle<Integer>) FieldHandles.getHandle("a", PacketPlayOutEntityStatus.class);

    private static final FieldHandle<Byte> statusHandle = (FieldHandle<Byte>) FieldHandles.getHandle("b", PacketPlayOutEntityStatus.class);

    private final PacketPlayOutEntityStatus packet;

    public OutEntityStatusV1_8(PacketPlayOutEntityStatus packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public Entity getEntity(NMSWorld world) {
        WorldServer ws = (WorldServer) world.getHandle();
        return ws.a(entityHandle.get(this.packet)).getBukkitEntity();
    }

    public int getEntityID() {
        return entityHandle.get(this.packet).intValue();
    }

    public byte getCode() {
        return statusHandle.get(this.packet).byteValue();
    }
}