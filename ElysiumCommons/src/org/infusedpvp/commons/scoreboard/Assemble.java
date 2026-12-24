
package org.infusedpvp.commons.scoreboard;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public class Assemble {
    private JavaPlugin plugin;
    private AssembleAdapter adapter;
    private Map<UUID, AssembleBoard> boards;
    private AssembleThread thread;
    private AssembleListener listeners;
    private long ticks = 2L;
    private boolean hook = true;
    private AssembleStyle assembleStyle;
    private boolean debugMode;

    public Assemble(JavaPlugin plugin, AssembleAdapter adapter) {
        this.assembleStyle = AssembleStyle.KOHI;
        this.debugMode = true;
        if (plugin == null) {
            throw new RuntimeException("Assemble can not be instantiated without a plugin instance!");
        } else {
            this.plugin = plugin;
            this.adapter = adapter;
            this.boards = new ConcurrentHashMap();
            this.setup();
        }
    }

    public void setup() {
        this.listeners = new AssembleListener(this);
        this.plugin.getServer().getPluginManager().registerEvents(this.listeners, this.plugin);
        if (this.thread != null) {
            this.thread.stop();
            this.thread = null;
        }

        Iterator var1 = Bukkit.getOnlinePlayers().iterator();

        while(var1.hasNext()) {
            Player player = (Player)var1.next();
            this.getBoards().putIfAbsent(player.getUniqueId(), new AssembleBoard(player, this));
        }

        this.thread = new AssembleThread(this);
    }

    public void cleanup() {
        if (this.thread != null) {
            this.thread.stop();
            this.thread = null;
        }

        if (this.listeners != null) {
            HandlerList.unregisterAll(this.listeners);
            this.listeners = null;
        }

        Iterator var1 = this.getBoards().keySet().iterator();

        while(var1.hasNext()) {
            UUID uuid = (UUID)var1.next();
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                this.getBoards().remove(uuid);
                player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
            }
        }

    }

    public void setPlugin(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void setAdapter(AssembleAdapter adapter) {
        this.adapter = adapter;
    }

    public void setBoards(Map<UUID, AssembleBoard> boards) {
        this.boards = boards;
    }

    public void setThread(AssembleThread thread) {
        this.thread = thread;
    }

    public void setListeners(AssembleListener listeners) {
        this.listeners = listeners;
    }

    public void setTicks(long ticks) {
        this.ticks = ticks;
    }

    public void setHook(boolean hook) {
        this.hook = hook;
    }

    public void setAssembleStyle(AssembleStyle assembleStyle) {
        this.assembleStyle = assembleStyle;
    }

    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
    }

    public JavaPlugin getPlugin() {
        return this.plugin;
    }

    public AssembleAdapter getAdapter() {
        return this.adapter;
    }

    public Map<UUID, AssembleBoard> getBoards() {
        return this.boards;
    }

    public AssembleThread getThread() {
        return this.thread;
    }

    public AssembleListener getListeners() {
        return this.listeners;
    }

    public long getTicks() {
        return this.ticks;
    }

    public boolean isHook() {
        return this.hook;
    }

    public AssembleStyle getAssembleStyle() {
        return this.assembleStyle;
    }

    public boolean isDebugMode() {
        return this.debugMode;
    }
}
