package org.infusedpvp.features.types.crew;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.crew.command.ChooseCrewCommand;
import org.infusedpvp.features.types.crew.command.CrewCommand;
import org.infusedpvp.features.types.crew.data.Crew;
import org.infusedpvp.features.types.crew.listener.CrewListener;
import org.infusedpvp.features.types.crew.manager.CrewManager;
import org.infusedpvp.features.types.crew.placeholder.PlaceholderAPIHook;
import org.infusedpvp.features.types.crew.task.CrewTask;

public class CrewFeature extends Feature {
    private CrewManager manager;

    public void setManager(CrewManager manager) {
        this.manager = manager;
    }

    public CrewManager getManager() {
        return this.manager;
    }

    public CrewFeature() {
        super("Crews", "&b&lCrews &8➼ &7");
    }

    public void onEnable() {
        this.manager = new CrewManager(this);
        registerListener(new CrewListener(this));
        new PlaceholderAPIHook(this).register();
        registerCommands();
        RunnableBuilder.bind(new CrewTask(this)).runSyncTimer(20L, 300L);
    }

    private void registerCommands() {
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(Crew.class, c -> {
            String arg = c.popFirstArg();
            Crew crew = this.manager.getCrewByName(arg);
            if (crew != null)
                return crew;
            throw new InvalidCommandArgument(prefix("&cThe crew '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("crews", c -> this.manager.getRegistered().stream().map(Crew::getFriendlyName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new CrewCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ChooseCrewCommand(this));
    }
}


 