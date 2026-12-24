package org.infusedpvp.factionextras.util.nms.tileentities;

import org.bukkit.entity.EntityType;

public interface NMSMobSpawner extends NMSTileEntity {
    int getSpawnDelay();

    void setSpawnDelay(int paramInt);

    EntityType getEntityType();

    void setEntityType(EntityType paramEntityType);
}