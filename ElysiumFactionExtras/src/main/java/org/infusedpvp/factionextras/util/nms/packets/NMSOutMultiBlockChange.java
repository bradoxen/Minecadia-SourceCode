package org.infusedpvp.factionextras.util.nms.packets;

import org.infusedpvp.factionextras.util.nms.struct.Position;

import java.util.List;

public interface NMSOutMultiBlockChange extends NMSPacket {
    List<Position> getPositions();
}