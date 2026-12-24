package org.infusedpvp.factionextras.util.nms.ver.chunks;

import net.minecraft.server.v1_8_R3.Chunk;
import org.infusedpvp.factionextras.util.nms.chunks.NMSChunk;
import org.infusedpvp.factionextras.util.nms.chunks.NMSChunkSection;

public class ChunkV1_8 implements NMSChunk {
    private final Chunk chunk;

    public ChunkV1_8(Chunk chunk) {
        this.chunk = chunk;
    }

    public Object getHandle() {
        return this.chunk;
    }

    public NMSChunkSection getSection(int y) {
        return new ChunkSectionV1_8(this.chunk.getSections()[y]);
    }

    public void clearTileEntities() {
        this.chunk.tileEntities.clear();
    }
}