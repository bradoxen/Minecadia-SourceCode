package org.infusedpvp.factionextras.util.nms.ver.access;

import com.infusedpvp.commons.nbtapi.NBTCompoundList;
import com.infusedpvp.commons.nbtapi.NBTEntity;
import com.infusedpvp.commons.nbtapi.NBTListCompound;
import com.infusedpvp.commons.nbtapi.iface.ReadWriteNBT;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftCreature;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.util.Vector;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicEntities;
import org.infusedpvp.factionextras.util.nms.block.NMSBlockData;
import org.infusedpvp.factionextras.util.nms.struct.EntityAttribute;
import org.infusedpvp.factionextras.util.nms.ver.special.SpecialFallingBlockV1_8;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicEntities;
import org.infusedpvp.factionextras.util.nms.block.NMSBlockData;
import org.infusedpvp.factionextras.util.nms.ver.special.SpecialFallingBlockV1_8;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class MagicEntitiesV1_8 implements NMSMagicEntities {

    public GameProfile getGameProfile(Player player) {
        return ((CraftPlayer) player).getHandle().getProfile();
    }

    public Giant spawnGiantWithAI(Location location) {
        EntityGiantZombie giantZombie = (EntityGiantZombie) ((CraftWorld) location.getWorld()).createEntity(location, EntityType.GIANT.getEntityClass());
        giantZombie.loadChunks = true;
        WorldServer ws = ((CraftWorld) location.getWorld()).getHandle();
        giantZombie.goalSelector.a(0, new PathfinderGoalFloat(giantZombie));
        giantZombie.goalSelector.a(2, new PathfinderGoalMeleeAttack(giantZombie, EntityHuman.class, 1.0D, false));
        giantZombie.goalSelector.a(5, new PathfinderGoalMoveTowardsRestriction(giantZombie, 1.0D));
        giantZombie.goalSelector.a(7, new PathfinderGoalRandomStroll(giantZombie, 1.0D));
        giantZombie.goalSelector.a(8, new PathfinderGoalLookAtPlayer(giantZombie, EntityHuman.class, 8.0F));
        giantZombie.goalSelector.a(8, new PathfinderGoalRandomLookaround(giantZombie));
        giantZombie.goalSelector.a(4, new PathfinderGoalMeleeAttack(giantZombie, EntityIronGolem.class, 1.0D, true));
        giantZombie.goalSelector.a(6, new PathfinderGoalMoveThroughVillage(giantZombie, 1.0D, false));
        giantZombie.targetSelector.a(1, new PathfinderGoalHurtByTarget(giantZombie, true, EntityPigZombie.class));
        giantZombie.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget(giantZombie, EntityHuman.class, true));
        ws.addEntity(giantZombie);
        return (Giant) giantZombie.getBukkitEntity();
    }

    public Slime spawnSlimeWithSize(Location location, int size, double health) {
        EntitySlime entitySlime = new EntitySlime(((CraftWorld) location.getWorld()).getHandle());
        entitySlime.loadChunks = true;
        entitySlime.setSize(Math.max(size, 1));
        entitySlime.setPosition(location.getX(), location.getY(), location.getZ());
        ((CraftWorld) location.getWorld()).getHandle().addEntity(entitySlime);
        return (Slime) entitySlime.getBukkitEntity();
    }

    public Skeleton spawnWitherSkeleton(Location location) {
        EntitySkeleton entitySkeleton = new EntitySkeleton(((CraftWorld) location.getWorld()).getHandle());
        entitySkeleton.loadChunks = true;
        entitySkeleton.setSkeletonType(Skeleton.SkeletonType.WITHER.getId());
        entitySkeleton.setPosition(location.getX(), location.getY(), location.getZ());
        ((CraftWorld) location.getWorld()).getHandle().addEntity(entitySkeleton);
        return (Skeleton) entitySkeleton.getBukkitEntity();
    }

    public Guardian spawnElderGuardian(Location location) {
        EntityGuardian entityGuardian = new EntityGuardian(((CraftWorld) location.getWorld()).getHandle());
        entityGuardian.loadChunks = true;
        entityGuardian.setElder(true);
        entityGuardian.setPosition(location.getX(), location.getY(), location.getZ());
        ((CraftWorld) location.getWorld()).getHandle().addEntity(entityGuardian);
        return (Guardian) entityGuardian.getBukkitEntity();
    }

    public SmallFireball spawnBossFireball(Location location, LivingEntity spawner, Vector velocity, double damage) {
        EntitySmallFireball smallFireball = new EntitySmallFireball(((CraftWorld) location.getWorld()).getHandle(), ((CraftLivingEntity) spawner).getHandle(), velocity.getX(), velocity.getY(), velocity.getZ()) {
            protected void a(MovingObjectPosition movingobjectposition) {
                if (!this.world.isClientSide) {
                    if (movingobjectposition.entity != null && movingobjectposition.entity.getId() == spawner.getEntityId())
                        return;
                    Location spawnAt = new Location(this.world.getWorld(), this.locX, this.locY, this.locZ);
                    spawnAt.getWorld().playEffect(spawnAt, Effect.EXPLOSION_HUGE, 1);
                    List<Entity> entityList = new ArrayList(spawnAt.getWorld().getNearbyEntities(spawnAt, 3.0D, 3.0D, 3.0D));
                    for (Entity entity : entityList.stream().filter(z -> z instanceof Player).collect(Collectors.toList()))
                        ((LivingEntity) entity).damage(damage);
                }
            }
        };
        ((CraftWorld) location.getWorld()).getHandle().addEntity(smallFireball);
        return (SmallFireball) smallFireball.getBukkitEntity();
    }


    public void setLoadChunks(org.bukkit.entity.Entity entity, boolean value) {
        (((CraftEntity) entity).getHandle()).loadChunks = value;
    }

    public void setPersists(Creature entity, boolean value) {
        (((CraftCreature) entity).getHandle()).persistent = value;
    }

    @Override
    public <T extends org.bukkit.entity.Entity> T createEntity(org.bukkit.World paramWorld, Location paramLocation, Class<T> paramClass) {
        return (T) ((CraftWorld) paramWorld).createEntity(paramLocation, paramClass).getBukkitEntity();
    }

    @Override
    public <T extends org.bukkit.entity.Entity> T spawnEntity(org.bukkit.World paramWorld, Location paramLocation, Class<T> paramClass) {
        Entity entity = ((CraftWorld) paramWorld).createEntity(paramLocation, paramClass);
        ((CraftWorld) paramWorld).getHandle().addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return (T) entity.getBukkitEntity();
    }

    @Override
    public <T extends org.bukkit.entity.Entity> T spawnEntity(org.bukkit.World paramWorld, Location paramLocation, Class<T> paramClass, CreatureSpawnEvent.SpawnReason paramSpawnReason) {
        Entity entity = ((CraftWorld) paramWorld).createEntity(paramLocation, paramClass);
        ((CraftWorld) paramWorld).getHandle().addEntity(entity, paramSpawnReason);
        return (T) entity.getBukkitEntity();
    }

    public FallingBlock spawnFallingBlockLandCallback(Location location, NMSBlockData blockData, Consumer<FallingBlock> onLand) {
        SpecialFallingBlockV1_8 specialFallingBlockV1_8 = new SpecialFallingBlockV1_8(location, ((CraftWorld) location.getWorld()).getHandle(), location.getX(), location.getY(), location.getZ(), (IBlockData) blockData.getHandle(), onLand);
        specialFallingBlockV1_8.ticksLived = 1;
        ((CraftWorld) location.getWorld()).getHandle().addEntity(specialFallingBlockV1_8);
        return (FallingBlock) specialFallingBlockV1_8.getBukkitEntity();
    }

    public boolean canEntitySpawn(LivingEntity entity) {
        EntityLiving living = ((CraftLivingEntity) entity).getHandle();
        if (!(living instanceof EntityInsentient))
            return true;
        return ((EntityInsentient) living).canSpawn();
    }

    public void setAttribute(LivingEntity entity, EntityAttribute attribute, double value) {
        NBTEntity nbtEntity = new NBTEntity(entity);
        NBTCompoundList nbtCompoundList = nbtEntity.getCompoundList("Attributes");
        for (ReadWriteNBT nbtListCompound : nbtCompoundList) {
            switch (nbtListCompound.getString("Name")) {
                case "generic.attackDamage":
                    if (attribute == EntityAttribute.ATTACK_DAMAGE) {
                        nbtListCompound.setDouble("Base", value);
                        return;
                    }
                case "generic.knockbackResistance":
                    if (attribute == EntityAttribute.KB_RESISTANCE) {
                        nbtListCompound.setDouble("Base", value);
                        return;
                    }
                    nbtListCompound.setDouble("Base", value);
                case "generic.movementSpeed":
                    if (attribute == EntityAttribute.MOVEMENT_SPEED) {
                        nbtListCompound.setDouble("Base", value);
                        return;
                    }
                    nbtListCompound.setDouble("Base", value);
            }
        }
    }

    public void setNoClip(org.bukkit.entity.Entity entity, boolean value) {
        (((CraftEntity) entity).getHandle()).noclip = value;
    }

    public void setFromSpawner(org.bukkit.entity.Entity entity, boolean value) {
        (((CraftEntity) entity).getHandle()).fromMobSpawner = value;
    }

    public void setMobAI(org.bukkit.entity.Entity entity, boolean value) {
        setFromSpawner(entity, !value);
    }
}
