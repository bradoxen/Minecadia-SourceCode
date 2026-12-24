package org.infusedpvp.factionextras.util.nms.packets;

import org.infusedpvp.factionextras.util.nms.struct.Position;

public interface NMSOutBlockChange extends NMSPacket {
    Position getPosition();
}