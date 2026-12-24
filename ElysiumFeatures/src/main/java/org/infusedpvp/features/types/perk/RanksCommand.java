package org.infusedpvp.features.types.perk;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;

@CommandAlias("ranks")
public class RanksCommand extends BaseCommand {
    @Default
    public void onDefault(Player player) {
        RanksMenu.getInventory().open(player);
    }
}


