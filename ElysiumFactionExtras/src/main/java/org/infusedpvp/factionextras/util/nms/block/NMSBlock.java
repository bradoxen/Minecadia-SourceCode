package org.infusedpvp.factionextras.util.nms.block;

import org.infusedpvp.factionextras.util.nms.NMSObject;

public interface NMSBlock extends NMSObject {
    NMSBlockData getBlockData();

    NMSBlockData fromLegacyData(int paramInt);
}