package org.infusedpvp.features.types.event.citadel;

import java.beans.ConstructorProperties;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.concurrent.TimeUnit;

import org.infusedpvp.features.types.event.citadel.data.Citadel;
import org.infusedpvp.features.types.event.citadel.data.CitadelFile;

public class CitadelStartTask implements Runnable {
    private final CitadelFeature citadelFeature;

    private final CitadelFile citadelFile;

    @ConstructorProperties({"citadelFeature", "citadelFile"})
    public CitadelStartTask(CitadelFeature citadelFeature, CitadelFile citadelFile) {
        this.citadelFeature = citadelFeature;
        this.citadelFile = citadelFile;
    }

    public void run() {
        if (shouldRun()) {
            LocalDateTime localDate = LocalDateTime.ofInstant(Instant.now(), ZoneId.of("America/New_York"));
            if (localDate.getHour() >= 14) {
                Citadel citadel = this.citadelFeature.getByName("end");
                if (citadel != null) {
                    this.citadelFeature.setCitadel(citadel);
                    citadel.start();
                    saveLastRunTime();
                }
            }
        }
    }

    private boolean shouldRun() {
        long nextRunTime = this.citadelFile.getLong("nextRunTime", System.currentTimeMillis() + TimeUnit.DAYS.toMillis(2L));
        long currentTime = System.currentTimeMillis();
        return (currentTime >= nextRunTime);
    }

    private void saveLastRunTime() {
        long currentTime = System.currentTimeMillis();
        this.citadelFile.getConfig().set("lastRunTime", currentTime);
        this.citadelFile.getConfig().set("nextRunTime", currentTime + TimeUnit.DAYS.toMillis(2L));
        this.citadelFile.save();
    }
}


