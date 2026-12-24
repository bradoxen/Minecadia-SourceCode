package org.infusedpvp.factionextras.util.nms.access;

import com.mojang.authlib.GameProfile;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.util.Vector;
import org.infusedpvp.factionextras.util.nms.block.NMSBlockData;
import org.infusedpvp.factionextras.util.nms.struct.EntityAttribute;

import java.util.function.Consumer;

public interface NMSMagicEntities {
    GameProfile getGameProfile(Player paramPlayer);

    Giant spawnGiantWithAI(Location paramLocation);

    Slime spawnSlimeWithSize(Location paramLocation, int paramInt, double paramDouble);

    Skeleton spawnWitherSkeleton(Location paramLocation);

    Guardian spawnElderGuardian(Location paramLocation);

    SmallFireball spawnBossFireball(Location paramLocation, LivingEntity paramLivingEntity, Vector paramVector, double paramDouble);

    FallingBlock spawnFallingBlockLandCallback(Location paramLocation, NMSBlockData paramNMSBlockData, Consumer<FallingBlock> paramConsumer);

    boolean canEntitySpawn(LivingEntity paramLivingEntity);

    void setAttribute(LivingEntity paramLivingEntity, EntityAttribute paramEntityAttribute, double paramDouble);

    void setNoClip(Entity paramEntity, boolean paramBoolean);

    void setFromSpawner(Entity paramEntity, boolean paramBoolean);

    void setMobAI(Entity paramEntity, boolean paramBoolean);

    void setLoadChunks(Entity paramEntity, boolean paramBoolean);

    void setPersists(Creature paramCreature, boolean paramBoolean);

    <T extends Entity> T createEntity(World paramWorld, Location paramLocation, Class<T> paramClass);

    <T extends Entity> T spawnEntity(World paramWorld, Location paramLocation, Class<T> paramClass);

    <T extends Entity> T spawnEntity(World paramWorld, Location paramLocation, Class<T> paramClass, CreatureSpawnEvent.SpawnReason paramSpawnReason);
}
