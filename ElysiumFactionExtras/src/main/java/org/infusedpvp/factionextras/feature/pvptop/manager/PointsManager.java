package org.infusedpvp.factionextras.feature.pvptop.manager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.massivecraft.factions.Faction;
import lombok.Getter;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.pvptop.struct.FactionPoints;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class PointsManager {

    private final FactionExtras plugin;
    private final Gson gson;
    private final File dataFile;
    public final Map<String, FactionPoints> factionPointsMap;

    public PointsManager(FactionExtras plugin) {
        this.plugin = plugin;
        this.gson = new Gson();
        this.dataFile = new File(plugin.getDataFolder(), "factionPoints.json");
        this.factionPointsMap = new HashMap<>();
        loadFactionPoints();
    }

    public void addPoints(Faction faction, PointsSource source, int amount) {
        String factionId = faction.getId();
        FactionPoints factionPoints = factionPointsMap.getOrDefault(factionId, new FactionPoints());
        factionPoints.addPoints(source, amount);
        factionPointsMap.put(factionId, factionPoints);
    }

    public int getPoints(Faction faction, PointsSource source) {
        FactionPoints factionPoints = factionPointsMap.get(faction.getId());
        return factionPoints != null ? factionPoints.getPoints(source) : 0;
    }

    public int getTotalPoints(Faction faction) {
        FactionPoints factionPoints = factionPointsMap.get(faction.getId());
        return factionPoints != null ? factionPoints.getTotalPoints() : 0;
    }

    public void saveFactionPoints() {
        try (FileWriter writer = new FileWriter(dataFile)) {
            Map<String, Map<String, Integer>> map = new HashMap<>();
            for (Map.Entry<String, FactionPoints> entry : factionPointsMap.entrySet()) {
                map.put(entry.getKey(), entry.getValue().toMap());
            }
            gson.toJson(map, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save faction points data: " + e.getMessage());
        }
    }

    public void loadFactionPoints() {
        if (dataFile.exists()) {
            try (FileReader reader = new FileReader(dataFile)) {
                Type type = new TypeToken<Map<String, Map<String, Integer>>>() {}.getType();
                Map<String, Map<String, Integer>> map = gson.fromJson(reader, type);
                for (Map.Entry<String, Map<String, Integer>> entry : map.entrySet()) {
                    factionPointsMap.put(entry.getKey(), FactionPoints.fromMap(entry.getValue()));
                    Logger.log("[PVP TOP] Loaded a faction");
                }
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to load faction points data: " + e.getMessage());
            }
        }
    }

    public void initializeFactionPoints(String factionId) {
        if (!factionPointsMap.containsKey(factionId)) {
            factionPointsMap.put(factionId, new FactionPoints());
        }
    }

    public void removeFactionPoints(String factionId) {
        factionPointsMap.remove(factionId);
    }

    public void updateFactionId(String oldFactionId, String newFactionId) {
        if (factionPointsMap.containsKey(oldFactionId)) {
            FactionPoints points = factionPointsMap.remove(oldFactionId);
            factionPointsMap.put(newFactionId, points);
        }
    }

    public Map<String, FactionPoints> getFactionPointsMap() {
        return factionPointsMap;
    }
}