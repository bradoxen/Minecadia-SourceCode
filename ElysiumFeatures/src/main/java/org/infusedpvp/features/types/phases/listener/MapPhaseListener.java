package org.infusedpvp.features.types.phases.listener;

import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.phases.MapPhaseManager;
import org.infusedpvp.features.types.phases.data.Phase;

public class MapPhaseListener implements Listener {
    private final MapPhaseManager mapPhaseManager;

    public MapPhaseListener(MapPhaseManager mapPhaseManager) {
        this.mapPhaseManager = mapPhaseManager;
    }

    @EventHandler
    public void onBlazeKill(EntityDeathEvent event) {
        if (event.getEntity() instanceof org.bukkit.entity.Blaze &&
                event.getEntity().getKiller() != null) {
            Player player = event.getEntity().getKiller();
            Optional<Phase> currentPhaseOptional = this.mapPhaseManager.getCurrentPhase();
            if (currentPhaseOptional.isPresent() && currentPhaseOptional.get().equals(this.mapPhaseManager.getPhase("gatherer")))
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), StringUtil.format("crate givekey {0} universe {1}", player.getName(), 1));
        }
    }
}


