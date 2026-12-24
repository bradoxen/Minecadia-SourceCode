package org.infusedpvp.features.types.masks;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import com.comphenix.protocol.ProtocolLibrary;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;
import org.infusedpvp.features.types.masks.listener.MaskListener;
import org.infusedpvp.features.types.masks.listener.MaskVisualListener;
import org.infusedpvp.features.types.masks.manager.MaskRegistry;
import org.infusedpvp.features.types.masks.task.MermaidMaskTask;
import org.infusedpvp.features.types.masks.type.BandageMask;
import org.infusedpvp.features.types.masks.type.CarverMask;
import org.infusedpvp.features.types.masks.type.ChefMask;
import org.infusedpvp.features.types.masks.type.ControlMask;
import org.infusedpvp.features.types.masks.type.CorruptorMask;
import org.infusedpvp.features.types.masks.type.CrimsonMask;
import org.infusedpvp.features.types.masks.type.CupidMask;
import org.infusedpvp.features.types.masks.type.DavyJonesMask;
import org.infusedpvp.features.types.masks.type.FishermanMask;
import org.infusedpvp.features.types.masks.type.FounderMask;
import org.infusedpvp.features.types.masks.type.GhostMask;
import org.infusedpvp.features.types.masks.type.JellyfishMask;
import org.infusedpvp.features.types.masks.type.JokerMask;
import org.infusedpvp.features.types.masks.type.KingslayerMask;
import org.infusedpvp.features.types.masks.type.LeviathanMask;
import org.infusedpvp.features.types.masks.type.MermaidMask;
import org.infusedpvp.features.types.masks.type.MidasMask;
import org.infusedpvp.features.types.masks.type.PantherMask;
import org.infusedpvp.features.types.masks.type.ParrotMask;
import org.infusedpvp.features.types.masks.type.SantaMask;
import org.infusedpvp.features.types.masks.type.SorcererMask;
import org.infusedpvp.features.types.masks.type.TinkerMask;
import org.infusedpvp.features.types.masks.type.VampireMask;
import org.infusedpvp.features.types.masks.type.ZoidMask;
import org.infusedpvp.features.types.masks.type.ZooKeeperMask;

public class MasksFeature extends Feature {
    private MaskRegistry maskRegistry;

    public MaskRegistry getMaskRegistry() {
        return this.maskRegistry;
    }

    public MasksFeature() {
        super("Masks", "&e&lMasks &8➼ &7");
    }

    public void onEnable() {
        registerMasks();
        registerListeners();
        registerCommands();
        RunnableBuilder.bind(new MermaidMaskTask(this)).runSyncTimer(0L, 60L);
    }

    private void registerCommands() {
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(Mask.class, c -> {
            String arg = c.popFirstArg();
            Mask mask = this.maskRegistry.getByName(arg.toLowerCase());
            if (mask != null)
                return mask;
            throw new InvalidCommandArgument(prefix("&cThe masks '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("masks", context -> this.maskRegistry.getMasks().values().stream().map(mask -> mask.name).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new MaskCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new MasksCommand(this));
    }

    private void registerMasks() {
        this.maskRegistry = new MaskRegistry(this);
        Arrays.asList(new BandageMask(), new DavyJonesMask(), new GhostMask(), new JellyfishMask(), new PantherMask(), new ParrotMask(), new SantaMask(), new TinkerMask(), new ZoidMask(), new CorruptorMask(), new MidasMask(), new MermaidMask(), new CarverMask(), new FishermanMask(), new CupidMask(), new ChefMask(), new ControlMask(), new JokerMask(), new KingslayerMask(), new SorcererMask(), new LeviathanMask(), new ZooKeeperMask(), new VampireMask(), new CrimsonMask(), new FounderMask(this))

                .forEach(mask -> this.maskRegistry.registerMask(mask));
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new MaskListener(this.maskRegistry, this), FeaturesPlugin.getInstance());
        ProtocolLibrary.getProtocolManager().addPacketListener(new MaskVisualListener(this));
    }
}


