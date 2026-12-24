package org.infusedpvp.features.types.blockedcmds;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;

public class BlockedCommandsFeature extends Feature {
    private final Set<String> blockedCommands;

    private BlockedCommandsConfig config;

    public Set<String> getBlockedCommands() {
        return this.blockedCommands;
    }

    public BlockedCommandsConfig getConfig() {
        return this.config;
    }

    public BlockedCommandsFeature() {
        super("Blocked_Commands", "&e&lBlocked Commands &8➼ &7");
        this.blockedCommands = new HashSet<>();
    }

    public void onEnable() {
        this.config = new BlockedCommandsConfig();
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("blockedCommands", c -> this.blockedCommands.stream().map(command -> command.substring(1)).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new BlockedCommandsCommand(this));
        registerListener(new BlockedCommandsListener(this));
        this.blockedCommands.addAll(this.config.getStringList("blocked-commands"));
    }

    public void onDisable() {
        this.config.getConfig().set("blocked-commands", new ArrayList<>(this.blockedCommands));
        this.config.save();
    }

    public boolean addCommand(String command) {
        return this.blockedCommands.add((command.startsWith("/") ? command : ("/" + command)).toLowerCase().trim());
    }

    public boolean removeCommand(String command) {
        return this.blockedCommands.remove((command.startsWith("/") ? command : ("/" + command)).toLowerCase());
    }

    public boolean isBlocked(String command) {
        command = (command.startsWith("/") ? command : ("/" + command)).trim();
        String[] split = command.split(" ");
        return this.blockedCommands.stream().anyMatch(string -> {
            String[] splitCheck = string.split(" ");
            if (splitCheck.length > split.length)
                return false;
            int i = 0;
            while (i < splitCheck.length) {
                if (splitCheck[i].equalsIgnoreCase(split[i])) {
                    i++;
                    continue;
                }
                return false;
            }
            return true;
        });
    }
}


