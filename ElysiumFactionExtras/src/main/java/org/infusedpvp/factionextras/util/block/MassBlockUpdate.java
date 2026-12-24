
package org.infusedpvp.factionextras.util.block;

import org.bukkit.Chunk;

public interface MassBlockUpdate {
    public void addBlockAndChunk(int var1, int var2, int var3);

    public void addBlock(double var1, double var3, double var5);

    public void addBlock(int var1, int var2, int var3);

    public void addChunk(Chunk var1);

    public void runDebug();

    public void run();
}

