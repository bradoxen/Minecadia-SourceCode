package org.infusedpvp.features.types.arcade.struct;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class ArcadePlayer {
    private final UUID uuid;
    private final String name;
}
