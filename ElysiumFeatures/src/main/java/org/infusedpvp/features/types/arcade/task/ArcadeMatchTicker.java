package org.infusedpvp.features.types.arcade.task;

import org.bukkit.Bukkit;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;

public class ArcadeMatchTicker implements Runnable {
    private final ArcadeFeature feature;

    public ArcadeFeature getFeature() {
        return this.feature;
    }

    public ArcadeMatchTicker(ArcadeFeature feature) {
        this.feature = feature;
    }

    public void run() {
        for (MatchInfo info : this.feature.getManager().getCurrentMatches()) {
            info.tick();
        }
    }
}


