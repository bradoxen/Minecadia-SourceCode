package org.infusedpvp.factionextras.feature.infinitebucket.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.factionextras.feature.infinitebucket.InfiniteBucketFeature;
import org.infusedpvp.factionextras.feature.infinitebucket.struct.InfiniteBucketType;

@CommandAlias("inf|infinitebucket|infinitebuckets")
public class InfiniteBucketCommand extends BaseCommand {

    private final InfiniteBucketFeature feature;

    public InfiniteBucketCommand(InfiniteBucketFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onCommand(Player player) {
        player.sendMessage(feature.prefix("You have been given a infinite bucket."));
        player.getInventory().addItem(feature.getManager().getInfiniteBucketItem(InfiniteBucketType.UNKNOWN));
    }
}