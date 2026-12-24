package org.infusedpvp.factionextras.util.nms.packets;

import org.infusedpvp.factionextras.util.nms.struct.Position;

public interface NMSOutBreakAnimation extends NMSPacket {
    int getEntityID();

    int getBreakStage();

    Position getPosition();
}