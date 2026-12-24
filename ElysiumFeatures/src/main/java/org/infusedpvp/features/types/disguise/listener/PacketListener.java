package org.infusedpvp.features.types.disguise.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;

import java.lang.reflect.Field;

import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.disguise.DisguisesFeature;
import org.infusedpvp.features.types.disguise.service.DisguiseService;

public class PacketListener {
    public PacketListener(JavaPlugin plugin) {
        final DisguiseService disguiseService = FeatureManager.getInstance().getByClass(DisguisesFeature.class).getDisguiseService();
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(plugin, PacketType.Play.Server.NAMED_ENTITY_SPAWN) {
            public void onPacketSending(PacketEvent event) {
                int entityID = event.getPacket().getIntegers().readSafely(0);
                Player disguised = disguiseService.getDisguisedPlayers().get(entityID);
                if (disguised != null) {
                    event.setCancelled(true);
                    disguiseService.disguisePlayer(disguised, false, disguiseService.getDisguiseEntities().get(entityID));
                }
            }
        });
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(plugin, PacketType.Play.Server.ENTITY, PacketType.Play.Server.ENTITY_LOOK, PacketType.Play.Server.REL_ENTITY_MOVE, PacketType.Play.Server.REL_ENTITY_MOVE_LOOK, PacketType.Play.Server.ENTITY_TELEPORT, PacketType.Play.Server.ENTITY_HEAD_ROTATION) {
            public void onPacketSending(PacketEvent event) {
                int entityID = event.getPacket().getIntegers().readSafely(0);
                Integer disguiseID = disguiseService.getPlayerToDisguiseMap().get(entityID);
                if (disguiseID != null)
                    event.getPacket().getIntegers().writeSafely(0, disguiseID);
            }
        });
        try {
            final Field aField = PacketPlayOutEntityDestroy.class.getDeclaredField("a");
            aField.setAccessible(true);
            ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(plugin, PacketType.Play.Server.ENTITY_DESTROY) {
                public void onPacketSending(PacketEvent event) {
                    try {
                        PacketPlayOutEntityDestroy entityDestroy = (PacketPlayOutEntityDestroy) event.getPacket().getHandle();
                        int[] ids = (int[]) aField.get(entityDestroy);
                        for (int i = 0; i < ids.length; i++) {
                            int entityID = ids[i];
                            Integer disguiseID = disguiseService.getPlayerToDisguiseMap().get(entityID);
                            if (disguiseID != null)
                                ids[i] = disguiseID;
                        }
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(plugin, PacketType.Play.Client.USE_ENTITY) {
            public void onPacketReceiving(PacketEvent event) {
                if (event.getPacket().getEntityUseActions().readSafely(0) == EnumWrappers.EntityUseAction.ATTACK) {
                    int entityID = event.getPacket().getIntegers().readSafely(0);
                    Integer disguisedID = disguiseService.getDisguiseToPlayerMap().get(entityID);
                    if (disguisedID != null)
                        event.getPacket().getIntegers().writeSafely(0, disguisedID);
                }
            }
        });
    }
}


