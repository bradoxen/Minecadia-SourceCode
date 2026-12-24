package org.infusedpvp.features.types.deadmanchest.autostart;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.deadmanchest.DeadmanChestFeature;

public class AutoStartService {
    public static boolean disabled;

    private final int INTERVAL_MIN = 240;

    private final long INTERVAL_MS = 14400000L;

    public int secsUntilNext;

    private File autoStartSave;

    public AutoStartService(JavaPlugin plugin) {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists())
                dataFolder.mkdirs();
            this.autoStartSave = new File(dataFolder, "autostart-save.txt");
            if (!this.autoStartSave.exists())
                this.autoStartSave.createNewFile();
            loadTime();
            registerRunnable();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private void onStart() {
        FeatureManager.getInstance().getByClass(DeadmanChestFeature.class).getConquestGame().start();
    }

    private void loadTime() {
        try (BufferedReader br = new BufferedReader(new FileReader(this.autoStartSave))) {
            String line = br.readLine();
            if (line == null) {
                resetTime();
            } else {
                long lastTime = Long.parseLong(line);
                this.secsUntilNext = (int) ((lastTime - System.currentTimeMillis() + 14400000L) / 1000L);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void resetTime() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(this.autoStartSave))) {
            bw.write(System.currentTimeMillis() + "");
            bw.flush();
            this.secsUntilNext = 14400;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void registerRunnable() {
        new BukkitRunnable() {
            public void run() {
                if (AutoStartService.disabled)
                    return;
                if (AutoStartService.this.secsUntilNext > 0) {
                    int minutes = AutoStartService.this.secsUntilNext / 60, seconds = AutoStartService.this.secsUntilNext % 60;
                    if (seconds == 0 && (minutes == 10 || (minutes <= 5 && minutes > 0))) {
                        Bukkit.broadcastMessage(FeatureManager.getInstance().getByClass(DeadmanChestFeature.class).prefix("&3&lDead Man Chest&7 starting in {0} minutes!", minutes));
                    } else if (minutes == 0 && (seconds % 15 == 0 || seconds <= 10)) {
                        Bukkit.broadcastMessage(FeatureManager.getInstance().getByClass(DeadmanChestFeature.class).prefix("&3&lDead Man Chest&7 starting in {0} seconds!", seconds));
                    }
                }
                if (--AutoStartService.this.secsUntilNext <= 0) {
                    AutoStartService.this.resetTime();
                    AutoStartService.this.onStart();
                }
            }
        }.runTaskTimer(FeaturesPlugin.getInstance(), 20L, 20L);
    }
}


