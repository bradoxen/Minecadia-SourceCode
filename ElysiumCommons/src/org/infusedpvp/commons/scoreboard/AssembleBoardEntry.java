
package org.infusedpvp.commons.scoreboard;

import org.bukkit.ChatColor;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class AssembleBoardEntry {
    private final org.infusedpvp.commons.scoreboard.AssembleBoard board;
    private final int position;
    private String text;
    private String identifier;
    private Team team;

    public AssembleBoardEntry(org.infusedpvp.commons.scoreboard.AssembleBoard board, String text, int position) {
        this.board = board;
        this.text = text;
        this.position = position;
        this.identifier = this.board.getUniqueIdentifier(position);
        this.setup();
    }

    public void setup() {
        Scoreboard scoreboard = this.board.getScoreboard();
        if (scoreboard != null) {
            String teamName = this.identifier;
            if (teamName.length() > 16) {
                teamName = teamName.substring(0, 16);
            }

            Team team;
            if ((team = scoreboard.getTeam(teamName)) == null) {
                team = scoreboard.registerNewTeam(teamName);
            }

            if (team.getEntries() == null || team.getEntries().isEmpty() || !team.getEntries().contains(this.identifier)) {
                team.addEntry(this.identifier);
            }

            if (!this.board.getEntries().contains(this)) {
                this.board.getEntries().add(this);
            }

            this.team = team;
        }
    }

    public void send(int position) {
        if (this.text.length() > 16) {
            String prefix = this.text.substring(0, 16);
            String suffix;
            if (prefix.charAt(15) == 167) {
                prefix = prefix.substring(0, 15);
                suffix = this.text.substring(15);
            } else if (prefix.charAt(14) == 167) {
                prefix = prefix.substring(0, 14);
                suffix = this.text.substring(14);
            } else {
                suffix = ChatColor.getLastColors(prefix).equalsIgnoreCase(ChatColor.getLastColors(this.identifier)) ? this.text.substring(16) : ChatColor.getLastColors(prefix) + this.text.substring(16);
            }

            if (suffix.length() > 16) {
                suffix = suffix.substring(0, 16);
            }

            this.team.setPrefix(prefix);
            this.team.setSuffix(suffix);
        } else {
            this.team.setPrefix(this.text);
            this.team.setSuffix("");
        }

        Score score = this.board.getObjective().getScore(this.identifier);
        score.setScore(position);
    }

    public void remove() {
        this.board.getIdentifiers().remove(this.identifier);
        this.board.getScoreboard().resetScores(this.identifier);
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}
