package org.infusedpvp.features.types.balloons;

import co.aikar.commands.InvalidCommandArgument;
import lombok.Getter;
import org.bukkit.Material;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.commands.FounderItemsCommand;
import org.infusedpvp.features.types.balloons.command.BalloonCommand;
import org.infusedpvp.features.types.balloons.command.BalloonsCommand;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.balloons.data.NMSBalloon;
import org.infusedpvp.features.types.balloons.data.config.FounderBalloonConfig;
import org.infusedpvp.features.types.balloons.data.impl.*;
import org.infusedpvp.features.types.balloons.listener.BalloonListener;
import org.infusedpvp.features.types.balloons.struct.BalloonManager;
import org.infusedpvp.features.types.balloons.struct.BalloonUpdateTask;

import java.util.stream.Collectors;

@Getter
public class BalloonFeature extends Feature {
    private final BalloonManager manager;
    private final FounderBalloonConfig config;

    public BalloonFeature() {
        super("Balloons", "&a&lBalloons &8➼ &7");

        this.manager = new BalloonManager(this);
        registerListener(new BalloonListener(this));

        this.config = new FounderBalloonConfig();
        registerBalloons();

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(Balloon.class, c -> {
            String arg = c.popFirstArg();
            Balloon item = this.manager.getByName(arg);
            if (item != null)
                return item;
            throw new InvalidCommandArgument(prefix("&cThe balloon '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("balloons", context -> this.manager.getRegisteredBalloons().stream().map(Balloon::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new BalloonCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new BalloonsCommand(this));

        FounderItemsCommand.getFounders().add(this.manager.getByName("Founder").getBalloonItemAsItem());
        RunnableBuilder.bind(new BalloonUpdateTask(this)).runAsyncTimer(0L, 1L);
    }

    public void registerBalloons() {
        this.manager.registerBalloon(new CandyCaneBalloon());
        this.manager.registerBalloon(new SmokeBalloon());
        this.manager.registerBalloon(new SupremeBalloon());
        this.manager.registerBalloon(new IcyBalloon());
        this.manager.registerBalloon(new PokeballBalloon());
        this.manager.registerBalloon(new ArcadeBalloon());
        this.manager.registerBalloon(new AmeratsuBalloon());
        this.manager.registerBalloon(new GravityBalloon());
        this.manager.registerBalloon(new JuggernautBalloon());
        this.manager.registerBalloon(new GladiatorBalloon());
        this.manager.registerBalloon(new VoidBalloon());
        this.manager.registerBalloon(new FounderBalloon(this.manager));
    }

    public void onDisable() {
        AmeratsuBalloon.getWebs().forEach(location -> location.getBlock().setType(Material.AIR));
        this.manager.getActiveBalloons().values().forEach(balloon -> balloon.getBalloons().values().forEach(NMSBalloon::destroy));
    }
}


