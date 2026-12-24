package org.infusedpvp.features.types.event.stronghold;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.stronghold.command.StrongholdCommand;
import org.infusedpvp.features.types.event.stronghold.command.StrongholdsCommand;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;
import org.infusedpvp.features.types.event.stronghold.data.type.FrozenStronghold;
import org.infusedpvp.features.types.event.stronghold.data.type.InfernalStronghold;
import org.infusedpvp.features.types.event.stronghold.listener.StrongholdListener;
import org.infusedpvp.features.types.event.stronghold.manager.StrongholdManager;
import org.infusedpvp.features.types.event.stronghold.task.StrongholdPassiveTask;
import org.infusedpvp.features.types.event.stronghold.task.StrongholdTask;

public class StrongholdFeature extends Feature {
    private StrongholdManager manager;

    public StrongholdManager getManager() {
        return this.manager;
    }

    public StrongholdFeature() {
        super("Strongholds", "&5&lStrongholds &8➼ &7");
    }

    public void onEnable() {
        this.manager = new StrongholdManager(this);
        this.manager.registerStronghold(new InfernalStronghold());
        this.manager.registerStronghold(new FrozenStronghold());
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(Stronghold.class, c -> {
            String arg = c.popFirstArg();
            Stronghold stronghold = this.manager.findByName(arg.toLowerCase());
            if (stronghold != null)
                return stronghold;
            throw new InvalidCommandArgument(prefix("&cThe stronghold '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("strongholds", c -> this.manager.getRegisteredStrongholds().stream().map(Stronghold::getInternal).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new StrongholdCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new StrongholdsCommand(this));
        registerListener(new StrongholdListener(this));
        RunnableBuilder.bind(new StrongholdTask(this)).runAsyncTimer(200L, 5L);
        RunnableBuilder.bind(new StrongholdPassiveTask(this)).runSyncTimer(200L, 120L);
    }

    public void onDisable() {
        this.manager.saveStrongholds();
    }
}


 