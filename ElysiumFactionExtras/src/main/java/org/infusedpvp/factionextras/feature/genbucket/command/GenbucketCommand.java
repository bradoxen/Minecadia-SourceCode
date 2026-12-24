package org.infusedpvp.factionextras.feature.genbucket.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.factionextras.feature.genbucket.GenBucketFeature;
import org.infusedpvp.factionextras.feature.genbucket.struct.GenbucketType;
import org.infusedpvp.factionextras.feature.genbucket.GenBucketFeature;

@CommandAlias("gen|genbucket")
public class GenbucketCommand extends BaseCommand {

    private final GenBucketFeature feature;

    public GenbucketCommand(GenBucketFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onCommand(Player player) {
        player.sendMessage(feature.prefix("You have been given a genbucket."));
        player.getInventory().addItem(feature.getManager().getGenBucketItem(GenbucketType.UNKNOWN));
    }
}
