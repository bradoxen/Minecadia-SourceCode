package org.infusedpvp.factionextras.util.nms.chunks;

import org.infusedpvp.factionextras.util.nms.NMSObject;
import org.infusedpvp.factionextras.util.nms.NMSObject;

public interface NMSChunkProvider extends NMSObject {
    boolean isForceChunkLoad();

    void setForceChunkLoad(boolean paramBoolean);

    NMSChunk getOrCreateChunk(int paramInt1, int paramInt2);

    void saveChunk(NMSChunk paramNMSChunk);
}