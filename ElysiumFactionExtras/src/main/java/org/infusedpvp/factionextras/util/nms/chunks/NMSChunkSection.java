package org.infusedpvp.factionextras.util.nms.chunks;

import org.bukkit.Material;
import org.infusedpvp.factionextras.util.nms.NMSObject;
import org.infusedpvp.factionextras.util.nms.NMSObject;

public interface NMSChunkSection extends NMSObject {
    void setType(int paramInt1, int paramInt2, int paramInt3, Material paramMaterial);
}