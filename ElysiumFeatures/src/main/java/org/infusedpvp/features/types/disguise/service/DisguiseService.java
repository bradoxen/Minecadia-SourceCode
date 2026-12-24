package org.infusedpvp.features.types.disguise.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.runnable.RunnableBuilder;

public class DisguiseService {
    private final Map<Integer, Player> disguisedPlayers = new ConcurrentHashMap<>();

    public Map<Integer, Player> getDisguisedPlayers() {
        return this.disguisedPlayers;
    }

    private final Map<Integer, EntityLiving> disguiseEntities = new ConcurrentHashMap<>();

    public Map<Integer, EntityLiving> getDisguiseEntities() {
        return this.disguiseEntities;
    }

    private final Map<Integer, Integer> playerToDisguiseMap = new ConcurrentHashMap<>();

    public Map<Integer, Integer> getPlayerToDisguiseMap() {
        return this.playerToDisguiseMap;
    }

    private final Map<Integer, Integer> disguiseToPlayerMap = new ConcurrentHashMap<>();

    public Map<Integer, Integer> getDisguiseToPlayerMap() {
        return this.disguiseToPlayerMap;
    }

    public boolean isDisguised(Player player) {
        return (this.playerToDisguiseMap.get(player.getEntityId()) != null);
    }

    public void undisguisePlayer(Player player) {
        undisguisePlayer(player, true);
    }

    public void undisguisePlayer(Player player, boolean respawnPlayer) {
        RunnableBuilder.bind(() -> {
            int entityID = player.getEntityId();
            this.disguisedPlayers.remove(entityID);
            this.disguiseEntities.remove(entityID);
            Integer disguiseID = this.playerToDisguiseMap.get(entityID);
            if (disguiseID != null) {
                PacketPlayOutEntityDestroy entityDestroy = new PacketPlayOutEntityDestroy(disguiseID);
                sendPacketToOthers(entityDestroy, player);
                if (respawnPlayer)
                    for (Player online : Bukkit.getOnlinePlayers()) {
                        if (online != player) {
                            online.hidePlayer(player);
                            online.showPlayer(player);
                        }
                    }
            }
            disguiseID = this.playerToDisguiseMap.remove(entityID);
            if (disguiseID != null)
                this.disguiseToPlayerMap.remove(disguiseID);
        }).runSync();
    }

    public void disguisePlayer(Player player, boolean destroy, EntityLiving entityLiving) {
        RunnableBuilder.bind(() -> {
            this.disguisedPlayers.put(player.getEntityId(), player);
            this.disguiseEntities.put(player.getEntityId(), entityLiving);
            if (destroy) {
                PacketPlayOutEntityDestroy entityDestroy = new PacketPlayOutEntityDestroy(player.getEntityId());
                sendPacketToOthers(entityDestroy, player);
            }
            Location location = player.getLocation();
            entityLiving.setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
            this.playerToDisguiseMap.put(player.getEntityId(), entityLiving.getId());
            this.disguiseToPlayerMap.put(entityLiving.getId(), player.getEntityId());
            PacketPlayOutSpawnEntityLiving spawnEntityLiving = new PacketPlayOutSpawnEntityLiving(entityLiving);
            sendPacketToOthers(spawnEntityLiving, player);
        }).runSync();
    }

    private void sendPacketToOthers(Packet<?> packet, Player ignore) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other.getEntityId() != ignore.getEntityId())
                (((CraftPlayer) other).getHandle()).playerConnection.sendPacket(packet);
        }
    }

    public void onDisable() {
        for (Player disguised : this.disguisedPlayers.values())
            undisguisePlayer(disguised, false);
        this.disguisedPlayers.clear();
        this.disguiseEntities.clear();
        this.playerToDisguiseMap.clear();
        this.disguiseToPlayerMap.clear();
    }
}


 