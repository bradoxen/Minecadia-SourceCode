package org.infusedpvp.factionextras.util.nms.packets;

import org.bukkit.entity.Entity;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;

public interface NMSOutEntityStatus extends NMSPacket {
    Entity getEntity(NMSWorld paramNMSWorld);

    int getEntityID();

    byte getCode();
}