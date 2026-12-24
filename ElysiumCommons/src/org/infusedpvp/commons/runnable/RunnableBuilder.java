
package org.infusedpvp.commons.runnable;

import java.beans.ConstructorProperties;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.infusedpvp.commons.CommonsPlugin;

public class RunnableBuilder {
    public static BukkitScheduler scheduler = Bukkit.getScheduler();
    private final JavaPlugin plugin;
    private Runnable runnable;
    private int taskId;

    @ConstructorProperties({"plugin"})
    public RunnableBuilder(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public static RunnableBuilder forPlugin(JavaPlugin plugin) {
        return new RunnableBuilder(plugin);
    }

    public static RunnableBuilder bind(Runnable runnable) {
        return forPlugin(CommonsPlugin.getInstance()).with(runnable);
    }

    public RunnableBuilder with(Runnable runnable) {
        this.runnable = runnable;
        return this;
    }

    public void cancel() {
        scheduler.cancelTask(this.taskId);
        this.taskId = -1;
    }

    public boolean isCancelled() {
        return this.taskId == -1;
    }

    public boolean isQueued() {
        return !this.isCancelled() && scheduler.isQueued(this.taskId);
    }

    public boolean isRunning() {
        return !this.isCancelled() && scheduler.isCurrentlyRunning(this.taskId);
    }

    public int runSync() {
        this.taskId = scheduler.runTask(this.plugin, this.runnable).getTaskId();
        return this.taskId;
    }

    public int runSyncLater(long delay) {
        this.taskId = scheduler.runTaskLater(this.plugin, this.runnable, delay).getTaskId();
        return this.taskId;
    }

    public int runSyncTimer(long delay, long interval) {
        this.taskId = scheduler.runTaskTimer(this.plugin, this.runnable, delay, interval).getTaskId();
        return this.taskId;
    }

    public int runAsync() {
        this.taskId = scheduler.runTaskAsynchronously(this.plugin, this.runnable).getTaskId();
        return this.taskId;
    }

    public int runAsyncLater(long delay) {
        this.taskId = scheduler.runTaskLaterAsynchronously(this.plugin, this.runnable, delay).getTaskId();
        return this.taskId;
    }

    public int runAsyncTimer(long delay, long interval) {
        this.taskId = scheduler.runTaskTimerAsynchronously(this.plugin, this.runnable, delay, interval).getTaskId();
        return this.taskId;
    }
}
