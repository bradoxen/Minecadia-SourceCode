package org.infusedpvp.features.types.deadmanchest.service;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.Factions;

import java.io.File;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.apache.commons.io.FileUtils;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.features.utils.FLocationUtil;

public class WarzoneClaimService {
    private final JavaPlugin plugin;

    private final Queue<FLocation> tempClaimList;

    public WarzoneClaimService(JavaPlugin plugin) {
        this.tempClaimList = new ConcurrentLinkedQueue<>();
        this.plugin = plugin;
        unclaimSavedClaims();
    }

    public void onDisable() {
        unclaimAll();
    }

    public void tempClaimWarzone(List<FLocation> fLocationList) {
        Board board = Board.getInstance();
        for (FLocation fLocation : fLocationList)
            board.setFactionAt(Factions.getInstance().getWarZone(), fLocation);
        this.tempClaimList.addAll(fLocationList);
        saveTempClaimsAsync();
    }

    private void saveTempClaimsAsync() {
        this.plugin.getServer().getScheduler().runTaskAsynchronously(this.plugin, this::saveTempClaimsSync);
    }

    private void saveTempClaimsSync() {
        if (!this.plugin.getDataFolder().exists())
            this.plugin.getDataFolder().mkdirs();
        try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter(Files.newOutputStream(new File(this.plugin.getDataFolder(), "temp-claim-save.txt").toPath()), StandardCharsets.UTF_8)) {
            for (FLocation fLocation : this.tempClaimList)
                outputStreamWriter.write(fLocation.toString() + "\n");
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private void unclaimSavedClaims() {
        File file = new File(this.plugin.getDataFolder(), "temp-claim-save.txt");
        if (file.exists())
            try {
                Board board = Board.getInstance();
                for (String line : FileUtils.readLines(file, StandardCharsets.UTF_8)) {
                    try {
                        FLocation fLocation = FLocationUtil.fromString(line);
                        board.removeAt(fLocation);
                    } catch (Throwable t) {
                        t.printStackTrace();
                    }
                }
            } catch (Throwable t2) {
                t2.printStackTrace();
            }
    }

    public void unclaimAll() {
        Board board = Board.getInstance();
        FLocation fLocation;
        while ((fLocation = this.tempClaimList.poll()) != null)
            board.removeAt(fLocation);
        saveTempClaimsSync();
    }
}


