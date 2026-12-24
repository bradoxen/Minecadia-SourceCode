
package org.infusedpvp.commons.scoreboard.custom;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ScoreboardChangeEvent extends Event {
    private static final HandlerList HANDLERS_LIST = new HandlerList();
    private UUID uuid;
    private Board board;

    public ScoreboardChangeEvent(UUID uuid, Board board) {
        this.uuid = uuid;
        this.board = board;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(this.uuid);
    }

    public HandlerList getHandlers() {
        return HANDLERS_LIST;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public Board getBoard() {
        return this.board;
    }
}
