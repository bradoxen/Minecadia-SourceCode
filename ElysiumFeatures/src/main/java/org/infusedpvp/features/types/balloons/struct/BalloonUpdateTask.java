package org.infusedpvp.features.types.balloons.struct;

import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.balloons.data.NMSBalloon;

public class BalloonUpdateTask implements Runnable {
    private final BalloonFeature feature;

    public BalloonUpdateTask(BalloonFeature feature) {
        this.feature = feature;
    }

    public void run() {
        for (Balloon balloon : this.feature.getManager().getActiveBalloons().values()) {
            if (balloon == null)
                continue;

            balloon.getBalloons().values().forEach(NMSBalloon::tick);
        }
    }
}


