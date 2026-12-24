package org.infusedpvp.factionextras.util.nms.access;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.factionextras.util.nms.packets.NMSPacket;
import org.infusedpvp.factionextras.util.nms.struct.Position;

public interface NMSMagicPackets {
    NMSPacket createDestroyPacket(int... paramVarArgs);

    NMSPacket createBreakAnimationPacket(int paramInt1, Position paramPosition, int paramInt2);

    NMSPacket createSpawnEntityPacket(Entity paramEntity);

    NMSPacket createSpawnEntityLivingPacket(Entity paramEntity);

    NMSPacket createUpdateEntityMetadataPacket(Entity paramEntity);

    NMSPacket createEntityEffectPacket(LivingEntity paramLivingEntity, PotionEffect paramPotionEffect);

    NMSPacket createRemoveEntityEffectPacket(LivingEntity paramLivingEntity, PotionEffectType paramPotionEffectType);

    void sendPacket(Player paramPlayer, NMSPacket paramNMSPacket);
}