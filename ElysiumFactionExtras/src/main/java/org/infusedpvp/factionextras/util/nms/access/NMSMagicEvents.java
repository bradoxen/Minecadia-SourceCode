package org.infusedpvp.factionextras.util.nms.access;

import org.bukkit.entity.Entity;
import org.bukkit.event.player.PlayerFishEvent;

public interface NMSMagicEvents {
    Entity getFishingHook(PlayerFishEvent paramPlayerFishEvent);
}