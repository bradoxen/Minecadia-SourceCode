package org.infusedpvp.features.types.staff.task;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.staff.manager.StaffManager;

public class FreezeNotifierTask extends BukkitRunnable {
    public void run() {
        for (UUID uuid : StaffManager.getInstance().getFrozen()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                StaffManager.getInstance().getFrozen().remove(uuid);
                continue;
            }
            player.sendMessage(" ");
            player.sendMessage(StringUtil.color("&f████&c█&f████"));
            player.sendMessage(StringUtil.color("&f███&c█&0█&c█&f███"));
            player.sendMessage(StringUtil.color("&f██&c█&6█&0█&6█&c█&f██"));
            player.sendMessage(StringUtil.color("&f██&c█&6█&0█&6█&c█&f██ &eYou have been frozen for a &6screenshare&e."));
            player.sendMessage(StringUtil.color("&f██&c█&6█&0█&6█&c█&f██ &eIf you log out, you will be &4banned&e."));
            player.sendMessage(StringUtil.color("&f█&c█&6█████&c█&f█ &eDiscord Link&7: &fdiscord.gg/infusedpvp"));
            player.sendMessage(StringUtil.color("&c█&6███&0█&6███&c█"));
            player.sendMessage(StringUtil.color("&c█████████"));
            player.sendMessage(" ");
        }
    }
}


