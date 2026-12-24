package org.infusedpvp.factionextras.util.nms.item;

import org.infusedpvp.factionextras.util.nms.NMSObject;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;

public interface NMSItem extends NMSObject {
    float getDestroySpeed(NMSItemStack paramNMSItemStack, NMSBlock paramNMSBlock);

    NMSItemStack newStack(int paramInt);
}