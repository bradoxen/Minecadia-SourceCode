package org.infusedpvp.features.types.blockedcmds;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class BlockedCommandsListener implements Listener {
    public BlockedCommandsFeature feature;

    public BlockedCommandsListener(BlockedCommandsFeature feature) {
        this.feature = feature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String command = event.getMessage().toLowerCase();
        if (!this.feature.isBlocked(command))
            return;
        Player player = event.getPlayer();
        if (!player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(this.feature.prefix("&cThe command '/{0}' is currently blocked. Please refer to a staff member if you believe this is an issue.", command.startsWith("/") ? command.substring(1) : command));
        } else {
            player.sendMessage(this.feature.prefix("&cThis command is currently blocked, but you've been allowed to execute it since you're OP."));
        }
    }
}


