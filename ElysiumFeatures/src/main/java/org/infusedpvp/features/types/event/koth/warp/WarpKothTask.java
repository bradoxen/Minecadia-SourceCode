package org.infusedpvp.features.types.event.koth.warp;

import java.beans.ConstructorProperties;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.concurrent.TimeUnit;

import org.infusedpvp.features.types.event.koth.KothFeature;
import org.infusedpvp.features.types.event.koth.data.Koth;

public class WarpKothTask implements Runnable {
    private final KothFeature kothSystem;

    private boolean alreadyRan;

    @ConstructorProperties({"kothSystem"})
    public WarpKothTask(KothFeature kothSystem) {
        this.kothSystem = kothSystem;
    }

    public void run() {
        if (this.alreadyRan)
            return;

        if (this.kothSystem.getKoth() != null)
            return;

        if (this.kothSystem.getNextKoth() > System.currentTimeMillis() && this.kothSystem.getNextKoth() - System.currentTimeMillis() <= TimeUnit.MINUTES.toMillis(160L))
            return;

        LocalDateTime localDate = LocalDateTime.ofInstant(Instant.now(), ZoneId.of("America/New_York"));

        if (localDate.getHour() >= 14) {
            this.alreadyRan = true;
            Koth koth = this.kothSystem.getByName("warp");

            if (koth != null) {
                this.kothSystem.setKoth(koth);
                koth.start();
            }
        }
    }
}


 