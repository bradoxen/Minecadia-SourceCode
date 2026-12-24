package org.infusedpvp.factionextras.feature.wild.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.factionextras.feature.wild.WildFeature;
import org.infusedpvp.factionextras.feature.wild.menu.WildMenu;

@CommandAlias("wild|wilderness")
public class WildCommand extends BaseCommand {

    private final WildFeature feature;

    public WildCommand(WildFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onCommand(Player player) {
        Cooldown cooldown = feature.getManager().getCooldowns().get(player.getUniqueId());
        if (cooldown != null && !cooldown.isOver()) {
            player.sendMessage(feature.prefix("&cYou are currently on a cooldown for {0}.", cooldown.getFormattedTime()));
            return;
        }
        World world = player.getWorld();
        if (!world.getName().equalsIgnoreCase("world")) {
            player.sendMessage(feature.prefix("&cYou must be in the main /spawn world to use this command."));
            return;
        }

        WildMenu.getInventory().open(player);
    }
}
