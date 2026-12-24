
package org.infusedpvp.commons.scoreboard.custom;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public abstract class Board {
    public final JavaPlugin main;

    public Board(JavaPlugin main) {
        this.main = main;
        if (this instanceof Listener) {
            this.main.getServer().getPluginManager().registerEvents((Listener)this, this.main);
        }

    }

    public void call(UUID uuid) {
        ScoreboardChangeEvent event = new ScoreboardChangeEvent(uuid, this);
        this.main.getServer().getPluginManager().callEvent(event);
    }

    public abstract String getInternalName();

    public abstract String getTitle(Player var1);

    public abstract List<String> getLines(Player var1);

    public abstract ScoreboardPriority getPriority();

    public JavaPlugin getMain() {
        return this.main;
    }
}
