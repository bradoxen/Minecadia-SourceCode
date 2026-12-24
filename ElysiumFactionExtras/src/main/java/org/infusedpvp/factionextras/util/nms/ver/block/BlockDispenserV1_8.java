package org.infusedpvp.factionextras.util.nms.ver.block;

import net.minecraft.server.v1_8_R3.BlockDispenser;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.SourceBlock;
import org.infusedpvp.factionextras.util.nms.block.NMSDispenser;
import org.infusedpvp.factionextras.util.nms.struct.Direction;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;
import org.infusedpvp.factionextras.util.nms.block.NMSDispenser;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;

public class BlockDispenserV1_8 extends BlockV1_8 implements NMSDispenser {
    public BlockDispenserV1_8(BlockDispenser dispenser) {
        super(dispenser);
    }

    public Direction getFacing(Position position, NMSWorld world) {
        SourceBlock sourceBlock = new SourceBlock((net.minecraft.server.v1_8_R3.World) world.getHandle(), new BlockPosition(position.getX(), position.getY(), position.getZ()));
        return Direction.fromOrdinal(BlockDispenser.b(sourceBlock.f()).a());
    }
}