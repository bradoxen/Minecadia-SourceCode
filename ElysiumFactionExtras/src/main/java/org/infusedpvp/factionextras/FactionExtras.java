package org.infusedpvp.factionextras;

import co.aikar.commands.PaperCommandManager;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.factionextras.feature.chunkbuster.ChunkBusterFeature;
import org.infusedpvp.factionextras.feature.chunkbusterold.ChunkbusterFeature;
import org.infusedpvp.factionextras.feature.chunkloader.ChunkLoaderFeature;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;
import org.infusedpvp.factionextras.feature.genbucket.GenBucketFeature;
import org.infusedpvp.factionextras.feature.infinitebucket.InfiniteBucketFeature;
import org.infusedpvp.factionextras.feature.mobstacking.MobStackingFeature;
import org.infusedpvp.factionextras.feature.printer.PrinterFeature;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.regenbucket.RegenBucketFeature;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.factionextras.feature.wild.WildFeature;
import org.infusedpvp.factionextras.util.nms.NMS;
import org.infusedpvp.features.FeatureManager;

@Getter
public class FactionExtras extends JavaPlugin {

    @Getter
    private static FactionExtras instance;
    private PaperCommandManager paperCommandManager;

    public void onEnable() {
        instance = this;
        paperCommandManager = new PaperCommandManager(this);
        NMS.initialize();
        FeatureManager.getInstance().loadFeature(new MobStackingFeature());
        FeatureManager.getInstance().loadFeature(new SpawnerStackingFeature());
        FeatureManager.getInstance().loadFeature(new FTopFeature());
        FeatureManager.getInstance().loadFeature(new PrinterFeature());
        FeatureManager.getInstance().loadFeature(new WildFeature());
        FeatureManager.getInstance().loadFeature(new ChunkBusterFeature());
        FeatureManager.getInstance().loadFeature(new InfiniteBucketFeature());
        FeatureManager.getInstance().loadFeature(new RegenBucketFeature());
        FeatureManager.getInstance().loadFeature(new GenBucketFeature());
        FeatureManager.getInstance().loadFeature(new ChunkLoaderFeature());
        FeatureManager.getInstance().loadFeature(new PvPTopFeature());
    }

    public void onDisable() {
        instance = null;

        FeatureManager.getInstance().getByClass(MobStackingFeature.class).onDisable();

    }

}
