package org.infusedpvp.factionextras.util.nms.block;

import org.infusedpvp.factionextras.util.nms.struct.Direction;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;

public interface NMSDispenser extends NMSBlock {
    Direction getFacing(Position paramPosition, NMSWorld paramNMSWorld);
}