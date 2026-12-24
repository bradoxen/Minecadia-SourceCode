package org.infusedpvp.factionextras.util.nms.ver.access;

import org.bukkit.entity.Entity;
import org.bukkit.event.player.PlayerFishEvent;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicEvents;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicEvents;

public class MagicEventsV1_8 implements NMSMagicEvents {
    public Entity getFishingHook(PlayerFishEvent event) {
        return event.getHook();
    }
}