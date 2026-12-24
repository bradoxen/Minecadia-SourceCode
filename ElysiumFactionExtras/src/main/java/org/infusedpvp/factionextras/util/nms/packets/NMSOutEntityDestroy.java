package org.infusedpvp.factionextras.util.nms.packets;

public interface NMSOutEntityDestroy extends NMSPacket {
    int[] getToDestroy();
}