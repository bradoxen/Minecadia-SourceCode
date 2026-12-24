package org.infusedpvp.features.types.event.stronghold.task;

import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;

public class StrongholdPassiveTask implements Runnable {
    private final StrongholdFeature strongholdSystem;

    public StrongholdPassiveTask(StrongholdFeature strongholdSystem) {
        this.strongholdSystem = strongholdSystem;
    }

    public void run() {
        for (Stronghold stronghold : this.strongholdSystem.getManager().getRegisteredStrongholds()) {
            if (stronghold.getController() != null)
                stronghold.applyPassiveEffects(stronghold.getController());
        }
    }
}


