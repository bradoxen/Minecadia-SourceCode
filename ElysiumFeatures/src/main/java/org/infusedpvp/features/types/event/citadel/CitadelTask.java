package org.infusedpvp.features.types.event.citadel;

import com.google.common.util.concurrent.AtomicDouble;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.infusedpvp.features.types.event.citadel.data.Citadel;

public class CitadelTask implements Runnable {
    private final CitadelFeature citadelFeature;

    private long lastMessage;

    @ConstructorProperties({"citadelFeature"})
    public CitadelTask(CitadelFeature citadelFeature) {
        this.citadelFeature = citadelFeature;
    }

    public void run() {
        Citadel citadel = this.citadelFeature.getCitadel();
        if (citadel == null)
            return;
        citadel.updateHologram();
        citadel.checkCapper();
        if (citadel.getCapper() == null)
            return;
        AtomicDouble percentage = citadel.getPercentage();
        if (percentage.addAndGet(0.0556D) >= 100.0D) {
            citadel.end();
            return;
        }
        if (percentage.get() > 0.0D && percentage.get() % 20.0D == 0.0D && percentage.get() < 100.0D) {
            if (System.currentTimeMillis() - this.lastMessage < 12000L)
                return;
            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(this.citadelFeature.prefix("The {0} Citadel &7has reached &a{1}%&7! Don't let anyone else capture it!", citadel.getDisplayName(), String.format("%.2f", percentage.get())));
            Bukkit.broadcastMessage(" ");
            this.lastMessage = System.currentTimeMillis();
        }
    }
}


