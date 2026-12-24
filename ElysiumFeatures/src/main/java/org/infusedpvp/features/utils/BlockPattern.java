package org.infusedpvp.features.utils;

import java.util.Random;

import net.minecraft.server.v1_8_R3.Blocks;
import net.minecraft.server.v1_8_R3.IBlockData;

public class BlockPattern {
    private final Random random = new Random();

    public IBlockData[][] generateRandomPattern() {
        IBlockData[][] pattern = new IBlockData[5][5];
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++)
                pattern[x][z] = this.random.nextBoolean() ? Blocks.NETHERRACK.getBlockData() : Blocks.END_STONE.getBlockData();
        }
        return pattern;
    }
}


