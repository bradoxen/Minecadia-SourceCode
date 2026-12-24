package org.infusedpvp.features.types.event.catandmouse.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.event.catandmouse.CatAndMouseFeature;

import java.time.Instant;

@CommandAlias("cnm")
public class CatAndMouseCommand extends BaseCommand {
    private final CatAndMouseFeature feature;

    public CatAndMouseCommand(CatAndMouseFeature feature) {
        this.feature = feature;
    }

    @Subcommand("start")
    @CommandPermission("command.cnm")
    public void onStart(CommandSender sender, Player player) {
        feature.start(player, Instant.now());
    }

    @Subcommand("stop")
    @CommandPermission("command.cnm")
    public void onStop(CommandSender sender) {
        feature.end();
    }
}
