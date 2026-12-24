
package org.infusedpvp.commons.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class AssembleListener implements Listener {
    private final org.infusedpvp.commons.scoreboard.Assemble assemble;

    public AssembleListener(org.infusedpvp.commons.scoreboard.Assemble assemble) {
        this.assemble = assemble;
    }

    @EventHandler(
            priority = EventPriority.NORMAL
    )
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.getAssemble().getBoards().put(event.getPlayer().getUniqueId(), new org.infusedpvp.commons.scoreboard.AssembleBoard(event.getPlayer(), this.getAssemble()));
    }

    @EventHandler(
            priority = EventPriority.HIGHEST
    )
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.getAssemble().getBoards().remove(event.getPlayer().getUniqueId());
        event.getPlayer().setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public org.infusedpvp.commons.scoreboard.Assemble getAssemble() {
        return this.assemble;
    }
}
