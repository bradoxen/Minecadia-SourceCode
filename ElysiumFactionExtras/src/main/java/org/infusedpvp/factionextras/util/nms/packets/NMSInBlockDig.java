package org.infusedpvp.factionextras.util.nms.packets;

import org.infusedpvp.factionextras.util.nms.struct.Position;

public interface NMSInBlockDig extends NMSPacket {
    Position getPosition();

    DigType getDigType();

    enum DigType {
        START, STOP, ABORT, DROP_ALL, DROP_ITEM, RELEASE, SWAP_HANDS
    }
}