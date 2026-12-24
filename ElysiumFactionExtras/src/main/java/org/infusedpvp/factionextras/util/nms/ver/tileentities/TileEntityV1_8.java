package org.infusedpvp.factionextras.util.nms.ver.tileentities;

import net.minecraft.server.v1_8_R3.TileEntity;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.tileentities.NMSTileEntity;
import org.infusedpvp.factionextras.util.nms.ver.block.BlockV1_8;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;

public class TileEntityV1_8 implements NMSTileEntity {
    private final TileEntity tileEntity;

    public TileEntityV1_8(TileEntity tileEntity) {
        this.tileEntity = tileEntity;
    }

    public Object getHandle() {
        return this.tileEntity;
    }

    public Position getPosition() {
        return new Position(this.tileEntity.getPosition().getX(), this.tileEntity.getPosition().getY(), this.tileEntity.getPosition().getZ());
    }

    public NMSBlock getBlock() {
        return new BlockV1_8(this.tileEntity.w());
    }
}