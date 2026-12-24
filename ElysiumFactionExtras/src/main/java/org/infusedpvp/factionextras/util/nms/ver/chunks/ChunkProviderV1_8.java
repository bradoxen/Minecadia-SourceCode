package org.infusedpvp.factionextras.util.nms.ver.chunks;

import net.minecraft.server.v1_8_R3.Chunk;
import net.minecraft.server.v1_8_R3.ChunkProviderServer;
import org.infusedpvp.factionextras.util.nms.chunks.NMSChunk;
import org.infusedpvp.factionextras.util.nms.chunks.NMSChunkProvider;

public class ChunkProviderV1_8 implements NMSChunkProvider {
    private final ChunkProviderServer handle;

    public ChunkProviderV1_8(ChunkProviderServer server) {
        this.handle = server;
    }

    public Object getHandle() {
        return this.handle;
    }

    public boolean isForceChunkLoad() {
        return this.handle.forceChunkLoad;
    }

    public void setForceChunkLoad(boolean value) {
        this.handle.forceChunkLoad = value;
    }

    public NMSChunk getOrCreateChunk(int x, int z) {
        return new ChunkV1_8(this.handle.getOrCreateChunk(x, z));
    }

    public void saveChunk(NMSChunk chunk) {
        this.handle.saveChunk((Chunk) chunk.getHandle());
    }
}