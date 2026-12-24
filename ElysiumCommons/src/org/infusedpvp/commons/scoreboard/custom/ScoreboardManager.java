
package org.infusedpvp.commons.scoreboard.custom;

import com.google.common.collect.Lists;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.infusedpvp.commons.scoreboard.Assemble;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.scoreboard.AssembleStyle;

public class ScoreboardManager {
    private final List<Board> scoreboards;
    private final Map<UUID, List<Board>> storedPlayers;
    private final JavaPlugin plugin;
    private final int tick;
    private final AssembleStyle assembleStyle;
    private Assemble assemble;

    public ScoreboardManager(JavaPlugin plugin, int tick, AssembleStyle assembleStyle) {
        this.plugin = plugin;
        this.tick = tick;
        this.assembleStyle = assembleStyle;
        this.scoreboards = new LinkedList();
        this.storedPlayers = new ConcurrentHashMap();
    }

    public void register() {
        this.assemble = new Assemble(this.plugin, new ScoreboardProvider(this));
        this.assemble.setTicks((long)this.tick);
        this.assemble.setAssembleStyle(this.assembleStyle);
    }

    public void addBoard(Board board) {
        this.scoreboards.add(board);
        this.sort();
    }

    public void call(UUID uuid, Board board) {
        ScoreboardChangeEvent event = new ScoreboardChangeEvent(uuid, board);
        this.plugin.getServer().getPluginManager().callEvent(event);
    }

    public void sort() {
        this.scoreboards.sort(new ScoreboardSorter());
    }

    public void sort(UUID uuid) {
        List<Board> boards = (List)this.storedPlayers.get(uuid);
        if (boards != null) {
            boards.sort(new ScoreboardSorter());
        }

    }

    public void addBoard(UUID uuid, Board board) {
        this.storedPlayers.computeIfAbsent(uuid, (k) -> {
            return new LinkedList();
        });
        if (!((List)this.storedPlayers.get(uuid)).contains(board)) {
            ((List)this.storedPlayers.get(uuid)).add(board);
        }

        this.sort(uuid);
    }

    public void removeBoard(UUID uuid, Board board) {
        List<Board> boards = (List)this.storedPlayers.get(uuid);
        if (boards != null) {
            boards.remove(board);
            this.sort(uuid);
        }

    }

    public Board getByName(String str) {
        return (Board)this.scoreboards.stream().filter((board) -> {
            return board.getInternalName().equalsIgnoreCase(str);
        }).findFirst().orElse(null);
    }

    public void kill(UUID uuid) {
        this.storedPlayers.remove(uuid);
    }

    public Board getHighestPriority(UUID uuid) {
        List<Board> boards = (List)this.storedPlayers.computeIfAbsent(uuid, (k) -> {
            return Lists.newArrayList(new Board[]{this.getByName("DEFAULT")});
        });
        return (Board)boards.get(0);
    }

    public List<Board> getScoreboards() {
        return this.scoreboards;
    }

    public Map<UUID, List<Board>> getStoredPlayers() {
        return this.storedPlayers;
    }

    public JavaPlugin getPlugin() {
        return this.plugin;
    }

    public int getTick() {
        return this.tick;
    }

    public AssembleStyle getAssembleStyle() {
        return this.assembleStyle;
    }

    public Assemble getAssemble() {
        return this.assemble;
    }
}
