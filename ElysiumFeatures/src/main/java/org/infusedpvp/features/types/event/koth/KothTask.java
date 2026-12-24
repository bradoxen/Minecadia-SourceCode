package org.infusedpvp.features.types.event.koth;

import com.google.common.util.concurrent.AtomicDouble;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.types.KothSet;
import org.infusedpvp.features.types.event.koth.data.Koth;

public class KothTask implements Runnable {
    private final KothFeature kothFeature;

    private long lastMessage;

    @ConstructorProperties({"kothFeature"})
    public KothTask(KothFeature kothFeature) {
        this.kothFeature = kothFeature;
    }

    public void run() {
        Koth koth = this.kothFeature.getKoth();

        if (koth == null)
            return;

        koth.updateHologram();
        koth.checkCapper();

        if (koth.getCapper() == null)
            return;

        AtomicDouble percentage = koth.getPercentage();
        double deltaToAdd = 0.2D;

        if(ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(koth.getCapper().getPlayer()) instanceof KothSet) {
            deltaToAdd = 0.4D;
        }

        if (percentage.addAndGet(deltaToAdd) >= 100.0D) {
            koth.end();
            return;
        }

        if (percentage.get() > 0.0D && percentage.get() % 20.0D == 0.0D && percentage.get() < 100.0D) {
            if (System.currentTimeMillis() - this.lastMessage < 12000L)
                return;

            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(this.kothFeature.prefix("The {0} KOTH &7has reached &a{1}%&7! Don't let anyone else capture it!", koth.getDisplayName(), String.format("%.2f", percentage.get())));
            Bukkit.broadcastMessage(" ");

            this.lastMessage = System.currentTimeMillis();
        }
    }
}


