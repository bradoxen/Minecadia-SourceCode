package org.infusedpvp.factionextras.util.nms.tileentities;

import org.infusedpvp.factionextras.util.nms.NMSObject;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.NMSObject;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;

public interface NMSTileEntityBeacon extends NMSObject {
    Position getPosition();

    NMSBlock getBlock();
}
