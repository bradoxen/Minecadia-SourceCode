package org.infusedpvp.factionextras.util.nms.ver.block;

import net.minecraft.server.v1_8_R3.IBlockData;
import org.infusedpvp.factionextras.util.nms.block.NMSBlockData;
import org.infusedpvp.factionextras.util.nms.block.NMSBlockData;

public class BlockDataV1_8 implements NMSBlockData {
    private final IBlockData data;

    public BlockDataV1_8(IBlockData data) {
        this.data = data;
    }

    public Object getHandle() {
        return this.data;
    }
}