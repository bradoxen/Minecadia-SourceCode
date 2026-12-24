package org.infusedpvp.features.types.event.stronghold.task;

import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;

public class StrongholdTask implements Runnable {
    private final StrongholdFeature strongholdSystem;

    private int counter = 0;

    public StrongholdTask(StrongholdFeature strongholdSystem) {
        this.strongholdSystem = strongholdSystem;
    }

    public void run() {
        for (Stronghold stronghold : this.strongholdSystem.getManager().getRegisteredStrongholds()) {
            stronghold.updatePercentage();
            stronghold.updateHologram();
            stronghold.checkOld();
            if (stronghold.getController() == null && stronghold.getPercentage() >= 100.0D) {
                stronghold.updateController();
            } else {
                if (stronghold.getController() == null || stronghold.getPercentage() > 0.0D)
                    continue;
                stronghold.setController(null);
            }
            if (this.counter >= 3600) {
                this.counter = 0;
                if (stronghold.getController() == null)
                    return;
                FeatureManager.getInstance().getByClass(PvPTopFeature.class).getPointsManager().addPoints(stronghold.getController(), PointsSource.STRONGHOLD, 5);
            }
        }
        this.counter++;
    }
}


 