package org.infusedpvp.features.types.arcade;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.command.ArcadeCommand;
import org.infusedpvp.features.types.arcade.data.ArcadeBlockedCommandsConfig;
import org.infusedpvp.features.types.arcade.listener.ArcadeHitListener;
import org.infusedpvp.features.types.arcade.listener.ArcadeLogicListener;
import org.infusedpvp.features.types.arcade.manager.ArcadeManager;
import org.infusedpvp.features.types.arcade.scoreboard.ArcadeScoreboard;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;
import org.infusedpvp.features.types.arcade.task.ArcadeMatchTicker;
import org.infusedpvp.modules.ModulesPlugin;

@Getter
public class ArcadeFeature extends Feature {
    private final ArcadeManager manager;

    private final ArcadeBlockedCommandsConfig commandsConfig;

    public ArcadeFeature() {
        super("Arcade", "&c&lArcade &8➼ &7");

        this.manager = new ArcadeManager(this);
        this.commandsConfig = new ArcadeBlockedCommandsConfig();
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ArcadeCommand(this));

        Bukkit.getPluginManager().registerEvents(new ArcadeHitListener(this), FeaturesPlugin.getInstance());
        Bukkit.getPluginManager().registerEvents(new ArcadeLogicListener(this.manager, this), FeaturesPlugin.getInstance());

        RunnableBuilder.bind(new ArcadeMatchTicker(this)).runAsyncTimer(20L, 20L);
        ModulesPlugin.getInstance().getScoreboardManager().addBoard(new ArcadeScoreboard(ModulesPlugin.getInstance().getScoreboardManager()));
    }

    public void onDisable() {
        for (MatchInfo info : this.manager.getCurrentMatches())
            info.reset();
    }
}


