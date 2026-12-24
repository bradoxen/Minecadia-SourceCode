
package org.infusedpvp.commons.scoreboard.custom;

import java.util.List;

import org.bukkit.entity.Player;
import org.infusedpvp.commons.scoreboard.AssembleAdapter;

public class ScoreboardProvider implements AssembleAdapter {
    private final ScoreboardManager scoreboardManager;

    public ScoreboardProvider(ScoreboardManager scoreboardManager) {
        this.scoreboardManager = scoreboardManager;
    }

    public String getTitle(Player player) {
        return this.scoreboardManager.getHighestPriority(player.getUniqueId()).getTitle(player);
    }

    public List<String> getLines(Player player) {
        return this.scoreboardManager.getHighestPriority(player.getUniqueId()).getLines(player);
    }
}
