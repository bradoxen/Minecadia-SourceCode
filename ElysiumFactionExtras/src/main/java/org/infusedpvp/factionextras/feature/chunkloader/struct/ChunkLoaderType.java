package org.infusedpvp.factionextras.feature.chunkloader.struct;

import lombok.Getter;

@Getter
public enum ChunkLoaderType {
    NORMAL("Normal", 1);

    private final String identifier;
    private final int radius;

    ChunkLoaderType(String identifier, int radius) {
        this.identifier = identifier;
        this.radius = radius;
    }
}
