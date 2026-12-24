package org.infusedpvp.features.types.disguise;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.disguise.data.DisguisePotionType;
import org.infusedpvp.features.types.disguise.listener.BukkitListener;
import org.infusedpvp.features.types.disguise.listener.PacketListener;
import org.infusedpvp.features.types.disguise.service.DisguiseService;

public class DisguisesFeature extends Feature {
    private DisguiseService disguiseService;

    public DisguiseService getDisguiseService() {
        return this.disguiseService;
    }

    public DisguisesFeature() {
        super("Disguise_Potion", "&d&lDisguises &8➼ &7");
    }

    public void onEnable() {
        this.disguiseService = new DisguiseService();
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("disguisePotionTypes", context -> Arrays.stream(DisguisePotionType.values()).map(Enum::name).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new DisguisePotionCommand(this));
        registerListener(new BukkitListener(this));
        new PacketListener(FeaturesPlugin.getInstance());
    }
}


