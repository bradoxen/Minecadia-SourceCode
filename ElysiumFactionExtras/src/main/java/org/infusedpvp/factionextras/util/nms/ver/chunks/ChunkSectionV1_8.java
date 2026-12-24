package org.infusedpvp.factionextras.util.nms.ver.chunks;

import net.minecraft.server.v1_8_R3.ChunkSection;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.util.CraftMagicNumbers;
import org.infusedpvp.factionextras.util.nms.chunks.NMSChunkSection;

public class ChunkSectionV1_8 implements NMSChunkSection {
    private final ChunkSection section;

    public ChunkSectionV1_8(ChunkSection section) {
        this.section = section;
    }

    public Object getHandle() {
        return this.section;
    }

    public void setType(int x, int y, int z, Material material) {
        if (this.section == null)
            return;
        this.section.setType(x, y, z, CraftMagicNumbers.getBlock(material).getBlockData());
    }
}