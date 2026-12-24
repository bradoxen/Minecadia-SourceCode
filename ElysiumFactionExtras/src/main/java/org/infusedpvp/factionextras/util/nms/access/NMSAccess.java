package org.infusedpvp.factionextras.util.nms.access;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.packets.NMSPacket;
import org.infusedpvp.factionextras.util.nms.server.NMSServer;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;

public interface NMSAccess {
    NMSServer getMinecraftServer();

    NMSWorld getWorld(World paramWorld);

    NMSMagicNumberAccess getMagicNumbers();

    NMSPacket wrapPacket(Object paramObject);

    NMSBlock getBlock(Material paramMaterial);

    NMSMagicEntities getMagicEntities();

    NMSMagicPackets getMagicPackets();

    NMSMagicItems getMagicItems();

    NMSMagicEvents getMagicEvents();


    void teleportPlayerNoEvent(Player paramPlayer, Location paramLocation);

    void sendActionBar(Player paramPlayer, String paramString);

    void sendTitle(Player paramPlayer, String paramString1, String paramString2, int paramInt1, int paramInt2, int paramInt3);

    long getCurrentTick();
}