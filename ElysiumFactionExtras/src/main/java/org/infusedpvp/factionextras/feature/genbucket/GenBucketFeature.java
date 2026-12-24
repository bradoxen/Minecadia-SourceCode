package org.infusedpvp.factionextras.feature.genbucket;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.genbucket.command.GenbucketCommand;
import org.infusedpvp.factionextras.feature.genbucket.listener.GenbucketListener;
import org.infusedpvp.factionextras.feature.genbucket.manager.GenBucketManager;
import org.infusedpvp.features.Feature;

@Getter
public class GenBucketFeature extends Feature {

    private GenBucketManager manager;

    public GenBucketFeature() {
        super("GenBuckets", "&6&lGen Bucket &8➼ &7");
    }

    @Override
    public void onEnable() {
        this.manager = new GenBucketManager(this);
        Bukkit.getPluginManager().registerEvents(new GenbucketListener(this), FactionExtras.getInstance());
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new GenbucketCommand(this));
    }

    @Override
    public void onDisable() {

    }


}
