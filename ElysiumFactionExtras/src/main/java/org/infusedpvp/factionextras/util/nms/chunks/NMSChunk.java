package org.infusedpvp.factionextras.util.nms.chunks;

import org.infusedpvp.factionextras.util.nms.NMSObject;
import org.infusedpvp.factionextras.util.nms.NMSObject;

public interface NMSChunk extends NMSObject {
    NMSChunkSection getSection(int paramInt);

    void clearTileEntities();
}