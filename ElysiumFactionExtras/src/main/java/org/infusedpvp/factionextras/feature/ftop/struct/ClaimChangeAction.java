package org.infusedpvp.factionextras.feature.ftop.struct;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;
@Getter
@Setter
public class ClaimChangeAction {
    private final UUID uuid;

    private final Integer[] chunkCoordinates;

    private final String world;

    private final ClaimChangeType claimChangeType;

    private final String faction;

    public ClaimChangeAction(String world, Integer[] chunkCoordinates, ClaimChangeType claimChangeType, String faction) {
        this.uuid = UUID.randomUUID();
        this.world = world;
        this.chunkCoordinates = chunkCoordinates;
        this.claimChangeType = claimChangeType;
        this.faction = faction;
    }



}