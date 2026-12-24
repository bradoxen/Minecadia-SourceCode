package org.infusedpvp.commons.commands;

import com.infusedpvp.commons.acf.BaseCommand;
import com.infusedpvp.commons.acf.PaperCommandManager;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.commands.impl.PingCommand;
import org.infusedpvp.commons.utils.LogUtil;

public class CommandManager {
    private final Set<BaseCommand> commands = new HashSet();
    private final PaperCommandManager commandManager;

    public CommandManager(JavaPlugin plugin) {
        this.commandManager = new PaperCommandManager(plugin);
        this.commandManager.enableUnstableAPI("help");
        this.commandManager.setDefaultExceptionHandler((command, registeredCommand, sender, args, t) -> {
            LogUtil.warning("Error occurred while executing command " + command.getName(), new Object[0]);
            return false;
        });
    }

    public void loadAll() {
        Stream.of(new PingCommand()).forEach((command) -> {
            if (this.commands.add(command)) {
                this.commandManager.registerCommand(command, true);
            }

        });
    }

    public void unloadAll() {
        try {
            this.commands.clear();
            this.commandManager.unregisterCommands();
        } catch (Exception var2) {
            var2.printStackTrace();
        }

    }

    public Set<BaseCommand> getCommands() {
        return this.commands;
    }

    public PaperCommandManager getCommandManager() {
        return this.commandManager;
    }
}
