package org.infusedpvp.features.types.event.outpost;

import java.beans.ConstructorProperties;

import org.infusedpvp.features.types.event.outpost.data.Outpost;

public class OutpostTask implements Runnable {
    private final OutpostFeature outpostFeature;

    @ConstructorProperties({"outpostFeature"})
    public OutpostTask(OutpostFeature outpostFeature) {
        this.outpostFeature = outpostFeature;
    }

    public void run() {
        for (Outpost outpost : this.outpostFeature.getOutposts().values()) {
            outpost.updatePercentage();
            outpost.updateHologram();
            outpost.checkOld();
            outpost.checkTimeCaptured();

            if (outpost.getController() == null && outpost.getPercentage().get() >= 100.0D) {
                outpost.updateController();
                continue;
            }

            if (outpost.getController() != null && outpost.getPercentage().get() <= 0.0D)
                outpost.setController(null);
        }
    }
}


