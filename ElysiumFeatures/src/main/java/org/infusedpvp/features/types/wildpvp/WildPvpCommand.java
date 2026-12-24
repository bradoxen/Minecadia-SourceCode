package org.infusedpvp.features.types.wildpvp;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Player;

@CommandAlias("pvp|wildpvp")
@CommandPermission("command.wildpvp")
public class WildPvpCommand extends BaseCommand {
    private final WildPvPFeature pvpSystem;

    @ConstructorProperties({"pvpSystem"})
    public WildPvpCommand(WildPvPFeature pvpSystem) {
        this.pvpSystem = pvpSystem;
    }

    @Default
    public void onPvp(Player player) {
        this.pvpSystem.openPvpQueue(player);
    }

    @Subcommand("top")
    public void onTop(Player player) {
        this.pvpSystem.openTopMenu(player);
    }
}


 