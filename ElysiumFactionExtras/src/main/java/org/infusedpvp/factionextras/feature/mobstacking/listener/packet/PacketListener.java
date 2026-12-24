package org.infusedpvp.factionextras.feature.mobstacking.listener.packet;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.mobstacking.manager.MobStackingManager;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedEntity;
import org.infusedpvp.factionextras.util.nms.NMS;
import org.infusedpvp.factionextras.util.nms.packets.NMSOutEntityStatus;
import org.infusedpvp.factionextras.util.nms.packets.NMSPacket;
import org.infusedpvp.factionextras.FactionExtras;

public class PacketListener extends PacketAdapter {

    private final MobStackingManager manager;

    public PacketListener(MobStackingManager manager) {
        super(FactionExtras.getInstance(), ListenerPriority.HIGHEST, PacketType.Play.Server.ENTITY_STATUS);
        this.manager = manager;
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        if (event.getPacket().getType() != PacketType.Play.Server.ENTITY_STATUS)
            return;
        NMSOutEntityStatus status = (NMSOutEntityStatus) NMS.getTheNMS().wrapPacket(event.getPacket().getHandle());
        int id = status.getEntityID();
        byte b = status.getCode();
        if (b != 3)
            return;
        StackedEntity nmsEntity = manager.getIntStackMap().get(id);
        if (nmsEntity == null)
            return;
        event.setCancelled(true);
        NMSPacket packet = NMS.getTheNMS().getMagicPackets().createDestroyPacket(id);
        NMS.getTheNMS().getMagicPackets().sendPacket(event.getPlayer(), packet);
    }
}
