
package org.infusedpvp.commons.scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class AssembleBoard {
    private final List<AssembleBoardEntry> entries = new ArrayList();
    private final List<String> identifiers = new ArrayList();
    private final UUID uuid;
    private final org.infusedpvp.commons.scoreboard.Assemble assemble;

    public AssembleBoard(Player player, org.infusedpvp.commons.scoreboard.Assemble assemble) {
        this.uuid = player.getUniqueId();
        this.assemble = assemble;
        this.setup(player);
    }

    private static String getRandomChatColor(int position) {
        return ChatColor.values()[position].toString();
    }

    public Scoreboard getScoreboard() {
        Player player = Bukkit.getPlayer(this.getUuid());
        return !this.getAssemble().isHook() && player.getScoreboard() == Bukkit.getScoreboardManager().getMainScoreboard() ? Bukkit.getScoreboardManager().getNewScoreboard() : player.getScoreboard();
    }

    public Objective getObjective() {
        Scoreboard scoreboard = this.getScoreboard();
        if (scoreboard.getObjective("Assemble") == null) {
            Objective objective = scoreboard.registerNewObjective("Assemble", "dummy");
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            objective.setDisplayName(this.getAssemble().getAdapter().getTitle(Bukkit.getPlayer(this.getUuid())));
            return objective;
        } else {
            return scoreboard.getObjective("Assemble");
        }
    }

    private void setup(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        player.setScoreboard(scoreboard);
        this.getObjective();
    }

    public AssembleBoardEntry getEntryAtPosition(int pos) {
        return pos >= this.entries.size() ? null : (AssembleBoardEntry)this.entries.get(pos);
    }

    public String getUniqueIdentifier(int position) {
        String identifier;
        for(identifier = getRandomChatColor(position) + ChatColor.WHITE; this.identifiers.contains(identifier); identifier = identifier + getRandomChatColor(position) + ChatColor.WHITE) {
        }

        if (identifier.length() > 16) {
            return this.getUniqueIdentifier(position);
        } else {
            this.identifiers.add(identifier);
            return identifier;
        }
    }

    public List<AssembleBoardEntry> getEntries() {
        return this.entries;
    }

    public List<String> getIdentifiers() {
        return this.identifiers;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public org.infusedpvp.commons.scoreboard.Assemble getAssemble() {
        return this.assemble;
    }
}
