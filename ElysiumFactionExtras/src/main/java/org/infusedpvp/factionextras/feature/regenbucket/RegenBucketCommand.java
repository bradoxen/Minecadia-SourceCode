package org.infusedpvp.factionextras.feature.regenbucket;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;

@CommandAlias("regen|regenbucket")
public class RegenBucketCommand extends BaseCommand {

    private final RegenBucketFeature regenBucketFeature;

    public RegenBucketCommand(RegenBucketFeature regenBucketFeature) {
        this.regenBucketFeature = regenBucketFeature;
    }

    @Default
    public void onRegenBucket(Player player) {
        player.getInventory().addItem(regenBucketFeature.getRegenBucket().clone());
    }
}
