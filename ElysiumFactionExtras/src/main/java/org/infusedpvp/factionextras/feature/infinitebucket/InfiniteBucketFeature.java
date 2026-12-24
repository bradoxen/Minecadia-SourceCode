package org.infusedpvp.factionextras.feature.infinitebucket;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.infinitebucket.command.InfiniteBucketCommand;
import org.infusedpvp.factionextras.feature.infinitebucket.listener.InfiniteBucketListener;
import org.infusedpvp.factionextras.feature.infinitebucket.manager.InfiniteBucketManager;
import org.infusedpvp.features.Feature;

@Getter
public class InfiniteBucketFeature extends Feature {

    private InfiniteBucketManager manager;

    public InfiniteBucketFeature() {
        super("InfinteBucket", "&9&lInfinite Buckets &8➼ &7");
    }

    @Override
    public void onEnable() {
        manager = new InfiniteBucketManager(this);
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new InfiniteBucketCommand(this));
        Bukkit.getPluginManager().registerEvents(new InfiniteBucketListener(this), FactionExtras.getInstance());
    }

    @Override
    public void onDisable() {

    }
}
