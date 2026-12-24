package org.infusedpvp.factionextras.util.nms.ver.access;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicPackets;
import org.infusedpvp.factionextras.util.nms.packets.NMSPacket;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.ver.packets.*;

public class MagicPacketsV1_8 implements NMSMagicPackets {
    public NMSPacket createDestroyPacket(int... ints) {
        return new OutEntityDestroyV1_8(new PacketPlayOutEntityDestroy(ints));
    }

    public NMSPacket createBreakAnimationPacket(int entityID, Position position, int breakStage) {
        return new OutBreakAnimationV1_8(new PacketPlayOutBlockBreakAnimation(entityID, new BlockPosition(position

                .getX(), position.getY(), position.getZ()), breakStage));
    }

    public NMSPacket createSpawnEntityPacket(Entity entity) {
        PacketPlayOutSpawnEntity spawnEntity = new PacketPlayOutSpawnEntity(((CraftEntity) entity).getHandle(), 0);
        return new OutSpawnEntityV1_8(spawnEntity);
    }

    public NMSPacket createSpawnEntityLivingPacket(Entity entity) {
        PacketPlayOutSpawnEntityLiving spawnEntity = new PacketPlayOutSpawnEntityLiving(((CraftLivingEntity) entity).getHandle());
        return new OutSpawnEntityLivingV1_8(spawnEntity);
    }

    public NMSPacket createUpdateEntityMetadataPacket(Entity entity) {
        PacketPlayOutEntityMetadata metadata = new PacketPlayOutEntityMetadata(entity.getEntityId(), ((CraftEntity) entity).getHandle().getDataWatcher(), false);
        return new OutEntityMetadataV1_8(metadata);
    }

    public NMSPacket createEntityEffectPacket(LivingEntity entity, PotionEffect effect) {
        MobEffect me = new MobEffect(effect.getType().getId(), effect.getDuration(), effect.getAmplifier(), effect.isAmbient(), effect.hasParticles());
        PacketPlayOutEntityEffect entityEffect = new PacketPlayOutEntityEffect(entity.getEntityId(), me);
        return new OutEntityEffectV1_8(entityEffect);
    }

    public NMSPacket createRemoveEntityEffectPacket(LivingEntity entity, PotionEffectType effect) {
        MobEffect me = new MobEffect(effect.getId(), 0);
        PacketPlayOutRemoveEntityEffect entityEffect = new PacketPlayOutRemoveEntityEffect(entity.getEntityId(), me);
        return new OutRemoveEntityEffectV1_8(entityEffect);
    }

    public void sendPacket(Player player, NMSPacket packet) {
        (((CraftPlayer) player).getHandle()).playerConnection.sendPacket((Packet) packet.getHandle());
    }
}
