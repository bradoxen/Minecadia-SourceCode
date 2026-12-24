package org.infusedpvp.factionextras.feature.regenbucket.event;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.event.InfusedEvent;

@Getter
public class RegenBucketPlaceEvent extends InfusedEvent {

    private final Player player;

    public RegenBucketPlaceEvent(Player player) {
        this.player = player;
    }

}
