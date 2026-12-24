package org.infusedpvp.factionextras.util.nms.ver.block;

import net.minecraft.server.v1_8_R3.Block;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.block.NMSBlockData;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.block.NMSBlockData;

public class BlockV1_8 implements NMSBlock {
    protected Block block;

    public BlockV1_8(Block block) {
        this.block = block;
    }

    public Object getHandle() {
        return this.block;
    }

    public NMSBlockData getBlockData() {
        return new BlockDataV1_8(this.block.getBlockData());
    }

    public NMSBlockData fromLegacyData(int data) {
        return new BlockDataV1_8(this.block.fromLegacyData(data));
    }
}