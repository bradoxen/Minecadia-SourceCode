package org.infusedpvp.factionextras.util.nms.ver.tileentities;

import net.minecraft.server.v1_8_R3.TileEntityMobSpawner;
import org.bukkit.entity.EntityType;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.tileentities.NMSMobSpawner;
import org.infusedpvp.factionextras.util.nms.ver.block.BlockV1_8;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;

public class MobSpawnerV1_8 implements NMSMobSpawner {
    private final TileEntityMobSpawner handle;

    public MobSpawnerV1_8(TileEntityMobSpawner handle) {
        this.handle = handle;
    }

    public Object getHandle() {
        return this.handle;
    }

    public int getSpawnDelay() {
        return (this.handle.getSpawner()).spawnDelay;
    }

    public void setSpawnDelay(int delay) {
        (this.handle.getSpawner()).spawnDelay = delay;
    }

    public EntityType getEntityType() {
        return EntityType.fromName(this.handle.getSpawner().getMobName());
    }

    public void setEntityType(EntityType entityType) {
        this.handle.getSpawner().setMobName(entityType.getName());
    }

    public Position getPosition() {
        return new Position(this.handle.getPosition().getX(), this.handle.getPosition().getY(), this.handle.getPosition().getZ());
    }

    public NMSBlock getBlock() {
        return new BlockV1_8(this.handle.w());
    }
}