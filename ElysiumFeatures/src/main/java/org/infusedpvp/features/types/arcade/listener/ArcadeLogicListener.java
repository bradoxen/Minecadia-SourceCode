package org.infusedpvp.features.types.arcade.listener;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.infusedpvp.commons.utils.TimeUtil;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.manager.ArcadeManager;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;
import org.infusedpvp.features.types.staff.manager.StaffManager;
import org.infusedpvp.modules.ModulesPlugin;

public class ArcadeLogicListener implements Listener {
    private final ArcadeManager arcadeManager;

    private final ArcadeFeature feature;

    @ConstructorProperties({"arcadeManager", "feature"})
    public ArcadeLogicListener(ArcadeManager arcadeManager, ArcadeFeature feature) {
        this.arcadeManager = arcadeManager;
        this.feature = feature;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        for (MatchInfo info : this.arcadeManager.getCurrentMatches())
            info.getHiddenPlayers().add(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        if(!this.feature.getManager().isInArcade(victim.getPlayer())) return;
        if (victim.getKiller() == null) return;

        MatchInfo info = this.feature.getManager().getPlayerMatch(victim);
        if (info != null && victim.getInventory().getSize() >= 0) {
            long length = System.currentTimeMillis() - info.getTimeStart();

            Bukkit.broadcastMessage(this.feature.prefix("{0} &fhas killed {1} &fin a &eArcade Match &7(Match Length: {2})", (info.getPlayer2() == victim) ? info.getPlayer1().getDisplayName() : ((info.getPlayer1() == victim) ? info.getPlayer2().getDisplayName() : ""), victim.getDisplayName(), TimeUtil.formatSeconds(length / 1000L)));
            ModulesPlugin.getInstance().getScoreboardManager().removeBoard(victim.getUniqueId(), ModulesPlugin.getInstance().getScoreboardManager().getByName("ARCADE_SCOREBOARD"));
        }
    }

    @EventHandler()
    public void onFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if(!this.feature.getManager().isInArcade(player)) return;
        if(player.getGameMode() == GameMode.CREATIVE) return;

        event.setCancelled(true);
        player.sendMessage(this.feature.prefix("You cannot enable flight in the arcade."));
        player.setAllowFlight(false);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!this.feature.getManager().isInArcade(event.getPlayer())) return;

        Player player = event.getPlayer();
        String message = event.getMessage().toLowerCase();

        if (event.getPlayer().isOp()) return;
        if (StaffManager.getInstance().isInStaffMode(player)) return;

        for (String string : this.feature.getCommandsConfig().getConfig().getStringList("commands")) {
            if (string.equals("*"))
                return;

            if (string.endsWith("*")) {
                if (message.startsWith("/" + string.split("\\*")[0]) || message.equalsIgnoreCase("/" + string.split(" \\*")[0])) {
                    return;
                }

                continue;
            }

            if (message.equalsIgnoreCase("/" + string)) {
                return;
            }
        }

        player.sendMessage(this.feature.prefix("&cYou cannot use that command whilst in arcade."));
        event.setCancelled(true);
    }
}


