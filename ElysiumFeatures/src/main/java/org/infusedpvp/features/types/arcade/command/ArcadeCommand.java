package org.infusedpvp.features.types.arcade.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.menu.ArcadeMatchesMenu;
import org.infusedpvp.features.types.arcade.menu.ArcadeMenu;
import org.infusedpvp.lootmanager.utils.RetroUtils;

@CommandAlias("arcade")
public class ArcadeCommand extends BaseCommand {
    private final ArcadeFeature feature;

    public ArcadeCommand(ArcadeFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDefault(Player player) {
        new ArcadeMenu(this.feature).getInventory().open(player);
    }

    @Subcommand("toggle")
    @CommandPermission("infused.admin")
    public void onToggle(Player player) {
        boolean toggle = this.feature.getManager().isOpened();
        player.sendMessage(this.feature.prefix("You have toggled arcade status to {0}&7.", RetroUtils.formatBoolean(!toggle)));
        this.feature.getManager().setOpened(!toggle);
    }

    @Subcommand("matches")
    @CommandPermission("infused.admin")
    public void onMatches(Player player) {
        new ArcadeMatchesMenu().getInventory().open(player);
    }
}


 